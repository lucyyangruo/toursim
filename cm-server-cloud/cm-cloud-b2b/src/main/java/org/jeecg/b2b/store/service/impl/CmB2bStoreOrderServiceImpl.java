package org.jeecg.b2b.store.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalog;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalogTier;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogMapper;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogTierMapper;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.mapper.CmB2bDeliveryMapper;
import org.jeecg.b2b.common.constant.B2bConstants;
import org.jeecg.b2b.common.util.OrderNoGenerator;
import org.jeecg.b2b.common.util.PriceTierCalculator;
import org.jeecg.b2b.payment.entity.CmB2bPayment;
import org.jeecg.b2b.payment.mapper.CmB2bPaymentMapper;
import org.jeecg.b2b.stock.service.ICmB2bStockService;
import org.jeecg.b2b.store.entity.*;
import org.jeecg.b2b.store.mapper.*;
import org.jeecg.b2b.settlement.service.ICmB2bSettlementService;
import org.jeecg.b2b.store.service.ICmB2bStoreOrderService;
import org.jeecg.b2b.store.service.ICmB2bStoreProductService;
import org.jeecg.b2b.store.service.ICmB2bStoreStockService;
import org.jeecg.b2b.store.vo.ConfirmReceiveVO;
import org.jeecg.b2b.store.vo.StoreOrderCreateVO;
import org.jeecg.b2b.store.vo.StoreOrderDetailVO;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteMapper;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CmB2bStoreOrderServiceImpl extends ServiceImpl<CmB2bStoreOrderMapper, CmB2bStoreOrder>
        implements ICmB2bStoreOrderService {

    @Autowired
    private CmB2bStoreMapper storeMapper;
    @Autowired
    private CmB2bPlatformCatalogMapper catalogMapper;
    @Autowired
    private CmB2bPlatformCatalogTierMapper catalogTierMapper;
    @Autowired
    private CmB2bSupplierQuoteMapper quoteMapper;
    @Autowired
    private ICmB2bStockService stockService;
    @Autowired
    private CmB2bStoreOrderItemMapper orderItemMapper;
    @Autowired
    private CmB2bPaymentMapper paymentMapper;
    @Autowired
    private CmB2bDeliveryMapper deliveryMapper;
    @Autowired
    private CmB2bStoreProductMapper storeProductMapper;
    @Autowired
    private ICmB2bStoreProductService storeProductService;
    @Autowired
    private ICmB2bStoreStockService storeStockService;
    @Autowired
    private ICmB2bSettlementService settlementService;

    /**
     * 门店下单主流程：校验门店资质 → 按目录阶梯价计算各商品实际单价 → 生成订单和明细快照
     * → 按 preferredQuoteId 锁供应商库存 → 创建支付记录（初始 OFFLINE）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreOrderDetailVO create(StoreOrderCreateVO vo) {
        // 1. 校验门店状态
        CmB2bStore store = storeMapper.selectById(vo.getStoreId());
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        Integer reviewStatus = store.getReviewStatus() != null ? store.getReviewStatus() : store.getStatus();
        Integer operationStatus = store.getOperationStatus() != null ? store.getOperationStatus() : store.getStatus();
        if (reviewStatus == null || reviewStatus != 1 || operationStatus == null || operationStatus != 1) {
            throw new JeecgBootException("门店尚未通过审核或未启用，无法下单");
        }
        if (vo.getItems() == null || vo.getItems().isEmpty()) {
            throw new JeecgBootException("订单明细不能为空");
        }

        // 2. 校验每个商品并计算价格
        List<String> catalogIds = vo.getItems().stream()
                .map(StoreOrderCreateVO.OrderItemVO::getCatalogId)
                .collect(Collectors.toList());
        List<CmB2bPlatformCatalogTier> allTiers = catalogTierMapper.selectByCatalogIds(catalogIds);
        Map<String, List<CmB2bPlatformCatalogTier>> tiersByCatalog = allTiers.stream()
                .collect(Collectors.groupingBy(CmB2bPlatformCatalogTier::getCatalogId));

        List<CmB2bStoreOrderItem> itemEntities = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (StoreOrderCreateVO.OrderItemVO itemVO : vo.getItems()) {
            CmB2bPlatformCatalog catalog = catalogMapper.selectById(itemVO.getCatalogId());
            if (catalog == null || catalog.getStatus() != 1) {
                throw new JeecgBootException("商品不存在或已下架：" + itemVO.getCatalogId());
            }
            int qty = itemVO.getQuantity();
            if (catalog.getMinOrderQty() != null && qty < catalog.getMinOrderQty()) {
                throw new JeecgBootException(catalog.getProductName() + " 最低起订量为 " + catalog.getMinOrderQty());
            }
            List<CmB2bPlatformCatalogTier> tiers = tiersByCatalog.getOrDefault(itemVO.getCatalogId(), Collections.emptyList());
            BigDecimal actualPrice = PriceTierCalculator.calcPrice(tiers, catalog.getBasePrice(), qty);
            BigDecimal subtotal = PriceTierCalculator.calcSubtotal(actualPrice, qty);
            totalAmount = totalAmount.add(subtotal);

            CmB2bStoreOrderItem item = new CmB2bStoreOrderItem();
            item.setCatalogId(itemVO.getCatalogId());
            item.setProductName(catalog.getProductName());
            item.setUnit(catalog.getUnit());
            item.setQuantity(qty);
            item.setCatalogPrice(catalog.getBasePrice());
            item.setActualPrice(actualPrice);
            item.setSubtotal(subtotal);
            item.setReceivedQty(0);
            item.setCreateTime(new Date());
            itemEntities.add(item);
        }

        // 3. 生成订单
        String orderNo = OrderNoGenerator.genOrderNo();
        String deliveryAddressJson = vo.getDeliveryAddress() != null
                ? JSON.toJSONString(vo.getDeliveryAddress()) : null;

        CmB2bStoreOrder order = new CmB2bStoreOrder();
        order.setOrderNo(orderNo);
        order.setStoreId(vo.getStoreId());
        order.setOrderStatus(0);
        order.setTotalAmount(totalAmount);
        order.setPaidAmount(BigDecimal.ZERO);
        order.setDeliveryAddress(deliveryAddressJson);
        order.setRemark(vo.getRemark());
        order.setPaymentMethod("OFFLINE");
        order.setExpiredTime(new Date(System.currentTimeMillis() + (long) B2bConstants.ORDER_EXPIRE_HOURS * 3600 * 1000));
        order.setCreateTime(new Date());
        save(order);

        // 4. 批量保存明细，回填 orderId
        for (CmB2bStoreOrderItem item : itemEntities) {
            item.setStoreOrderId(order.getId());
        }
        orderItemMapper.insert(itemEntities.get(0)); // 防止空列表，先做第一条
        for (int i = 1; i < itemEntities.size(); i++) {
            orderItemMapper.insert(itemEntities.get(i));
        }

        // 5. 逐项锁定供应商库存
        for (int i = 0; i < vo.getItems().size(); i++) {
            StoreOrderCreateVO.OrderItemVO itemVO = vo.getItems().get(i);
            CmB2bPlatformCatalog catalog = catalogMapper.selectById(itemVO.getCatalogId());
            if (catalog.getPreferredQuoteId() != null) {
                CmB2bSupplierQuote quote = quoteMapper.selectById(catalog.getPreferredQuoteId());
                if (quote != null) {
                    try {
                        stockService.lockStock(quote.getSupplierId(), quote.getProductId(),
                                itemVO.getQuantity(), order.getId());
                    } catch (JeecgBootException e) {
                        // 库存不足时仍允许下单但记录警告（V1简化）
                        log.warn("锁库存失败（库存不足），商品：{}，orderId：{}，msg：{}",
                                catalog.getProductName(), order.getId(), e.getMessage());
                    }
                }
            } else {
                log.warn("目录商品 {} 无preferredQuoteId，跳过锁库存", itemVO.getCatalogId());
            }
        }

        // 6. 保存支付记录（V1人工确认）
        CmB2bPayment payment = new CmB2bPayment();
        payment.setStoreOrderId(order.getId());
        payment.setStoreId(vo.getStoreId());
        payment.setPaymentAmount(totalAmount);
        payment.setPaymentMethod("OFFLINE");
        payment.setPaymentStatus(0);
        payment.setCreateTime(new Date());
        paymentMapper.insert(payment);

        // 回填 paymentId 到订单
        order.setPaymentId(payment.getId());
        updateById(order);

        return buildDetailVO(order, itemEntities, payment);
    }

    /**
     * 取消待支付订单（orderStatus=0）。
     * 逐条通过 catalog.preferredQuoteId 解锁已锁定的供应商库存，再将订单状态更新为已取消（6）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String id, String cancelReason) {
        CmB2bStoreOrder order = getById(id);
        if (order == null) {
            throw new JeecgBootException("订单不存在");
        }
        if (order.getOrderStatus() != 0) {
            throw new JeecgBootException("只能取消【待支付】状态的订单");
        }

        List<CmB2bStoreOrderItem> items = orderItemMapper.selectByOrderId(id);
        for (CmB2bStoreOrderItem item : items) {
            CmB2bPlatformCatalog catalog = catalogMapper.selectById(item.getCatalogId());
            if (catalog != null && catalog.getPreferredQuoteId() != null) {
                CmB2bSupplierQuote quote = quoteMapper.selectById(catalog.getPreferredQuoteId());
                if (quote != null) {
                    try {
                        stockService.unlockStock(quote.getSupplierId(), quote.getProductId(),
                                item.getQuantity(), id);
                    } catch (Exception e) {
                        log.warn("解锁库存失败，item：{}，msg：{}", item.getId(), e.getMessage());
                    }
                }
            }
        }

        order.setOrderStatus(6);
        order.setCancelReason(cancelReason);
        order.setCancelTime(new Date());
        order.setUpdateTime(new Date());
        updateById(order);
    }

    /**
     * 门店确认收货：更新发货记录状态 → 累加订单明细已收货数量 → 自动写入/更新门店库存。
     * 全部明细 receivedQty >= quantity 时关单（status=5）并触发结算单生成；否则置为部分收货（status=4）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(ConfirmReceiveVO vo) {
        // 1. 查发货单，校验状态
        CmB2bDelivery delivery = deliveryMapper.selectById(vo.getDeliveryId());
        if (delivery == null) {
            throw new JeecgBootException("发货单不存在");
        }
        if (delivery.getStatus() != 1) {
            throw new JeecgBootException("发货单状态非【已发货】，无法确认收货");
        }

        // 2. 更新发货单
        delivery.setStatus(2);
        delivery.setReceivedQty(vo.getReceivedQty());
        delivery.setReceivedTime(new Date());
        delivery.setReceiveRemark(vo.getReceiveRemark());
        delivery.setUpdateTime(new Date());
        deliveryMapper.updateById(delivery);

        // 3. 找到关联的订单明细
        List<CmB2bStoreOrderItem> items = orderItemMapper
                .selectByCollectiveItemIdAndStoreId(delivery.getCollectiveItemId(), delivery.getStoreId());
        if (items.isEmpty()) {
            log.warn("confirmReceive：未找到关联订单明细，collectiveItemId={}，storeId={}",
                    delivery.getCollectiveItemId(), delivery.getStoreId());
            return;
        }

        String storeOrderId = items.get(0).getStoreOrderId();

        for (CmB2bStoreOrderItem item : items) {
            // 4. 更新已收货数量
            int newReceived = (item.getReceivedQty() == null ? 0 : item.getReceivedQty()) + vo.getReceivedQty();
            item.setReceivedQty(newReceived);
            item.setUpdateTime(new Date());
            orderItemMapper.updateById(item);

            // 5. 自动写入/查找门店商品档案
            CmB2bStoreProduct storeProduct = storeProductMapper
                    .selectByStoreIdAndCatalogId(delivery.getStoreId(), item.getCatalogId());
            if (storeProduct == null) {
                storeProduct = new CmB2bStoreProduct();
                storeProduct.setStoreId(delivery.getStoreId());
                storeProduct.setCatalogId(item.getCatalogId());
                storeProduct.setProductName(item.getProductName());
                storeProduct.setSpec(item.getSpec());
                storeProduct.setUnit(item.getUnit());
                storeProduct.setStatus(1);
                storeProduct.setCreateTime(new Date());
                storeProductService.save(storeProduct);
            }

            // 6. 写入/更新门店库存
            storeStockService.addInbound(delivery.getStoreId(), storeProduct.getId(),
                    item.getCatalogId(), vo.getReceivedQty());
        }

        // 7. 检查该订单所有明细是否全部收货完毕
        List<CmB2bStoreOrderItem> allItems = orderItemMapper.selectByOrderId(storeOrderId);
        boolean allReceived = allItems.stream()
                .allMatch(i -> i.getReceivedQty() != null && i.getReceivedQty() >= i.getQuantity());

        CmB2bStoreOrder order = getById(storeOrderId);
        if (order != null) {
            order.setOrderStatus(allReceived ? 5 : 4);
            order.setUpdateTime(new Date());
            updateById(order);
            if (allReceived) {
                try {
                    settlementService.genSettlement(storeOrderId, delivery.getCollectiveOrderId());
                } catch (Exception e) {
                    log.warn("结算单生成异常，orderId={}，msg={}", storeOrderId, e.getMessage());
                }
            }
        }
    }

    /** 查询门店订单详情，含明细列表和支付信息。 */
    @Override
    public StoreOrderDetailVO detail(String id) {
        CmB2bStoreOrder order = getById(id);
        if (order == null) {
            throw new JeecgBootException("订单不存在");
        }
        List<CmB2bStoreOrderItem> items = orderItemMapper.selectByOrderId(id);
        CmB2bPayment payment = null;
        if (order.getPaymentId() != null) {
            payment = paymentMapper.selectById(order.getPaymentId());
        }
        return buildDetailVO(order, items, payment);
    }

    /** 门店订单分页列表，按 storeId 过滤，可选按 orderStatus 筛选，按创建时间降序。 */
    @Override
    public IPage<CmB2bStoreOrder> listByStore(String storeId, Integer orderStatus, Page<CmB2bStoreOrder> page) {
        QueryWrapper<CmB2bStoreOrder> qw = new QueryWrapper<>();
        qw.eq("store_id", storeId);
        if (orderStatus != null) {
            qw.eq("order_status", orderStatus);
        }
        qw.orderByDesc("create_time");
        return this.page(page, qw);
    }

    private StoreOrderDetailVO buildDetailVO(CmB2bStoreOrder order, List<CmB2bStoreOrderItem> items, CmB2bPayment payment) {
        StoreOrderDetailVO vo = new StoreOrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setStoreId(order.getStoreId());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setDeliveryAddress(order.getDeliveryAddress());
        vo.setExpiredTime(order.getExpiredTime());
        vo.setRemark(order.getRemark());

        List<StoreOrderDetailVO.ItemVO> itemVOs = items.stream().map(i -> {
            StoreOrderDetailVO.ItemVO iv = new StoreOrderDetailVO.ItemVO();
            iv.setId(i.getId());
            iv.setCatalogId(i.getCatalogId());
            iv.setProductName(i.getProductName());
            iv.setSpec(i.getSpec());
            iv.setUnit(i.getUnit());
            iv.setQuantity(i.getQuantity());
            iv.setCatalogPrice(i.getCatalogPrice());
            iv.setActualPrice(i.getActualPrice());
            iv.setSubtotal(i.getSubtotal());
            iv.setReceivedQty(i.getReceivedQty());
            return iv;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        if (payment != null) {
            StoreOrderDetailVO.PaymentInfoVO pvo = new StoreOrderDetailVO.PaymentInfoVO();
            pvo.setPaymentId(payment.getId());
            pvo.setPaymentAmount(payment.getPaymentAmount());
            pvo.setPaymentStatus(payment.getPaymentStatus());
            pvo.setPaymentMethod(payment.getPaymentMethod());
            vo.setPaymentInfo(pvo);
        }
        return vo;
    }
}
