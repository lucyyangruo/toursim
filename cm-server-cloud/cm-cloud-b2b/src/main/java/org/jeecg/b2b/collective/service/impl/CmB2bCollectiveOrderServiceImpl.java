package org.jeecg.b2b.collective.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalog;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogMapper;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrder;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrderItem;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveTriggerConfig;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderItemMapper;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderMapper;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveTriggerConfigMapper;
import org.jeecg.b2b.collective.mapper.CmB2bDeliveryMapper;
import org.jeecg.b2b.collective.service.ICmB2bCollectiveOrderService;
import org.jeecg.b2b.collective.vo.CollectiveDetailVO;
import org.jeecg.b2b.collective.vo.PendingOrderGroupVO;
import org.jeecg.b2b.collective.vo.SupplierConfirmVO;
import org.jeecg.b2b.collective.vo.TriggerVO;
import org.jeecg.b2b.common.constant.B2bConstants;
import org.jeecg.b2b.common.util.OrderNoGenerator;
import org.jeecg.b2b.common.util.PriceTierCalculator;
import org.jeecg.b2b.store.entity.CmB2bStoreOrder;
import org.jeecg.b2b.store.entity.CmB2bStoreOrderItem;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderItemMapper;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderMapper;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuoteTier;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteMapper;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierQuoteTierMapper;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CmB2bCollectiveOrderServiceImpl extends ServiceImpl<CmB2bCollectiveOrderMapper, CmB2bCollectiveOrder>
        implements ICmB2bCollectiveOrderService {

    @Autowired
    private CmB2bCollectiveOrderItemMapper collectiveItemMapper;
    @Autowired
    private CmB2bCollectiveTriggerConfigMapper triggerConfigMapper;
    @Autowired
    private CmB2bDeliveryMapper deliveryMapper;
    @Autowired
    private CmB2bSupplierQuoteMapper quoteMapper;
    @Autowired
    private CmB2bSupplierQuoteTierMapper quoteTierMapper;
    @Autowired
    private CmB2bPlatformCatalogMapper catalogMapper;
    @Autowired
    private CmB2bStoreOrderMapper storeOrderMapper;
    @Autowired
    private CmB2bStoreOrderItemMapper storeOrderItemMapper;

    /** 查询待集采订单，按目录商品聚合汇总数量和涉及订单数，结果用于展示集采触发前的待处理概览。 */
    @Override
    public List<PendingOrderGroupVO> getPendingOrders(String catalogId, String supplierId) {
        return baseMapper.getPendingOrders(catalogId, supplierId);
    }

    /** 幂等检查：同一供应商+目录是否已存在未完成的集采单，触发前调用以防重复生成。 */
    @Override
    public boolean hasActiveCollective(String supplierId, String catalogId) {
        List<CmB2bCollectiveOrder> active = baseMapper.selectActiveBySupplierAndCatalog(supplierId, catalogId);
        return active != null && !active.isEmpty();
    }

    /**
     * 集采触发主方法（手动/自动共用）。
     * 收集待集采明细 → 按目录分组 → 幂等检查 → 验证报价有效性 → 阶梯价计算
     * → 生成集采单和明细 → 回填 store_order_item.collective_item_id → 批量更新门店订单为集采中（2）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<CmB2bCollectiveOrder> trigger(TriggerVO vo) {
        // 1. Collect candidate store order items based on triggerMode
        List<CmB2bStoreOrderItem> candidates;
        if (B2bConstants.TRIGGER_MODE_BY_CATALOG.equals(vo.getTriggerMode())) {
            QueryWrapper<CmB2bStoreOrderItem> qw = new QueryWrapper<>();
            qw.eq("catalog_id", vo.getCatalogId()).isNull("collective_item_id");
            candidates = storeOrderItemMapper.selectList(qw);
        } else {
            // BY_ORDERS
            if (vo.getOrderIds() == null || vo.getOrderIds().isEmpty()) {
                return Collections.emptyList();
            }
            QueryWrapper<CmB2bStoreOrderItem> qw = new QueryWrapper<>();
            qw.in("store_order_id", vo.getOrderIds()).isNull("collective_item_id");
            candidates = storeOrderItemMapper.selectList(qw);
        }

        // Filter: parent order must have orderStatus=1 and item must not yet be linked to a collective item
        List<CmB2bStoreOrderItem> filtered = new ArrayList<>();
        for (CmB2bStoreOrderItem item : candidates) {
            CmB2bStoreOrder order = storeOrderMapper.selectById(item.getStoreOrderId());
            if (order == null || order.getOrderStatus() != 1 || item.getCollectiveItemId() != null) {
                continue;
            }
            filtered.add(item);
        }

        if (filtered.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. Group by catalogId
        Map<String, List<CmB2bStoreOrderItem>> byCatalog = filtered.stream()
                .collect(Collectors.groupingBy(CmB2bStoreOrderItem::getCatalogId));

        List<CmB2bCollectiveOrder> result = new ArrayList<>();
        Date now = new Date();

        // 3. Process each catalogId group
        for (Map.Entry<String, List<CmB2bStoreOrderItem>> entry : byCatalog.entrySet()) {
            String catalogId = entry.getKey();
            List<CmB2bStoreOrderItem> groupItems = entry.getValue();

            // a. Resolve quoteId
            String quoteId = vo.getSupplierQuoteId();
            if (quoteId == null || quoteId.isEmpty()) {
                CmB2bPlatformCatalog catalog = catalogMapper.selectById(catalogId);
                if (catalog == null) {
                    log.warn("trigger: 目录商品不存在，catalogId={}，跳过", catalogId);
                    continue;
                }
                quoteId = catalog.getPreferredQuoteId();
            }

            // b. Validate quote
            if (quoteId == null || quoteId.isEmpty()) {
                log.warn("trigger: catalogId={} 无有效报价ID，跳过", catalogId);
                continue;
            }
            CmB2bSupplierQuote quote = quoteMapper.selectById(quoteId);
            // Warn-only (not throw): an invalid quote on one catalog group must not block
            // collective orders for the remaining groups in the same trigger call.
            if (quote == null || quote.getStatus() != B2bConstants.QUOTE_STATUS_ACTIVE) {
                log.warn("trigger: 报价单不存在或未生效，quoteId={}，catalogId={}，跳过", quoteId, catalogId);
                continue;
            }

            // c. Get supplierId from quote
            String supplierId = quote.getSupplierId();

            // d. Idempotent check
            if (hasActiveCollective(supplierId, catalogId)) {
                log.info("trigger: 已存在活跃集采单，supplierId={}，catalogId={}，跳过", supplierId, catalogId);
                continue;
            }

            // e. Load catalog for product info (if not already loaded above)
            CmB2bPlatformCatalog catalog = catalogMapper.selectById(catalogId);
            if (catalog == null) {
                log.warn("trigger: 目录商品不存在，catalogId={}，跳过", catalogId);
                continue;
            }

            // f. Calculate total quantity
            int totalQty = groupItems.stream().mapToInt(CmB2bStoreOrderItem::getQuantity).sum();

            // e. Get quote tiers and calculate price
            List<CmB2bSupplierQuoteTier> tiers = quoteTierMapper.selectByQuoteId(quoteId);
            BigDecimal unitPrice = PriceTierCalculator.calcPrice(tiers, quote.getBasePrice(), totalQty);
            BigDecimal totalAmount = PriceTierCalculator.calcSubtotal(unitPrice, totalQty);

            // i. Generate collective order number
            String collectiveNo = OrderNoGenerator.genCollectiveNo();

            // j. Count distinct store orders
            long orderCount = groupItems.stream()
                    .map(CmB2bStoreOrderItem::getStoreOrderId)
                    .distinct()
                    .count();

            // Determine trigger type
            String triggerType = vo.getTriggerMode() != null ? vo.getTriggerMode() : B2bConstants.TRIGGER_TYPE_MANUAL;

            // Build and save collective order
            CmB2bCollectiveOrder co = new CmB2bCollectiveOrder();
            co.setCollectiveNo(collectiveNo);
            co.setSupplierId(supplierId);
            co.setOrderStatus(0);
            co.setTotalAmount(totalAmount);
            co.setOrderCount((int) orderCount);
            co.setTriggerType(triggerType);
            co.setRemark(vo.getRemark());
            co.setCreateTime(now);
            save(co);

            // k. Build and save collective order item
            CmB2bCollectiveOrderItem coItem = new CmB2bCollectiveOrderItem();
            coItem.setCollectiveOrderId(co.getId());
            coItem.setSupplierId(supplierId);
            coItem.setProductId(quote.getProductId());
            coItem.setCatalogId(catalogId);
            coItem.setProductName(catalog.getProductName());
            coItem.setUnit(catalog.getUnit());
            coItem.setTotalQty(totalQty);
            coItem.setDeliveredQty(0);
            coItem.setUnitPrice(unitPrice);
            coItem.setSubtotal(totalAmount);
            coItem.setQuoteId(quoteId);
            coItem.setCreateTime(now);
            collectiveItemMapper.insert(coItem);

            // l. Back-fill collectiveItemId on all related store order items
            for (CmB2bStoreOrderItem item : groupItems) {
                item.setCollectiveItemId(coItem.getId());
                item.setUpdateTime(now);
                storeOrderItemMapper.updateById(item);
            }

            // m. Bulk update store orders to status=2 (集采中)
            Set<String> distinctOrderIds = groupItems.stream()
                    .map(CmB2bStoreOrderItem::getStoreOrderId)
                    .collect(Collectors.toSet());
            for (String storeOrderId : distinctOrderIds) {
                CmB2bStoreOrder o = storeOrderMapper.selectById(storeOrderId);
                if (o != null) {
                    o.setOrderStatus(2);
                    o.setUpdateTime(now);
                    storeOrderMapper.updateById(o);
                }
            }

            result.add(co);
        }

        return result;
    }

    /** 支付确认后的自动集采检查：待集采总量超过 qtyThreshold，或最早订单距今超过 timeThresholdHours 时自动触发集采。 */
    @Override
    public void checkAndAutoTrigger(String catalogId) {
        // 1. Load active trigger config
        QueryWrapper<CmB2bCollectiveTriggerConfig> configQw = new QueryWrapper<>();
        configQw.eq("is_active", 1).orderByAsc("id");
        List<CmB2bCollectiveTriggerConfig> configs = triggerConfigMapper.selectList(configQw);
        if (configs == null || configs.isEmpty()) {
            log.info("无启用的集采触发配置，跳过自动检查");
            return;
        }
        CmB2bCollectiveTriggerConfig config = configs.get(0);

        // 2. Load all pending items for this catalogId
        QueryWrapper<CmB2bStoreOrderItem> qw = new QueryWrapper<>();
        qw.eq("catalog_id", catalogId).isNull("collective_item_id");
        List<CmB2bStoreOrderItem> pendingItems = storeOrderItemMapper.selectList(qw);

        // Filter to only items with parent order status=1
        List<CmB2bStoreOrderItem> validItems = new ArrayList<>();
        Map<String, CmB2bStoreOrder> orderCache = new HashMap<>();
        for (CmB2bStoreOrderItem item : pendingItems) {
            CmB2bStoreOrder order = orderCache.computeIfAbsent(item.getStoreOrderId(),
                    storeOrderMapper::selectById);
            if (order != null && order.getOrderStatus() == 1) {
                validItems.add(item);
            }
        }

        if (validItems.isEmpty()) {
            return;
        }

        // 3. Calculate total qty
        int totalQty = validItems.stream().mapToInt(CmB2bStoreOrderItem::getQuantity).sum();

        // 4. Find earliest order payment time
        Date earliestOrderTime = null;
        for (CmB2bStoreOrderItem item : validItems) {
            CmB2bStoreOrder order = orderCache.get(item.getStoreOrderId());
            if (order != null && order.getPaymentTime() != null) {
                if (earliestOrderTime == null || order.getPaymentTime().before(earliestOrderTime)) {
                    earliestOrderTime = order.getPaymentTime();
                }
            }
        }

        // 5. Check thresholds
        boolean qtyMet = config.getQtyThreshold() != null && totalQty >= config.getQtyThreshold();
        boolean timeMet = earliestOrderTime != null && config.getTimeThresholdHours() != null
                && (System.currentTimeMillis() - earliestOrderTime.getTime()) >= (long) config.getTimeThresholdHours() * 3600_000L;

        String triggerType;
        if (qtyMet) {
            triggerType = B2bConstants.TRIGGER_TYPE_QTY;
        } else if (timeMet) {
            triggerType = B2bConstants.TRIGGER_TYPE_TIME;
        } else {
            log.info("checkAndAutoTrigger: catalogId={} 未达到触发阈值，totalQty={}，跳过", catalogId, totalQty);
            return;
        }

        // 6. Build TriggerVO and call trigger
        TriggerVO triggerVO = new TriggerVO();
        triggerVO.setTriggerMode(B2bConstants.TRIGGER_MODE_BY_CATALOG);
        triggerVO.setCatalogId(catalogId);
        // override triggerType by setting remark; triggerType is stored on the order directly
        // We rely on trigger() to use triggerMode as triggerType, then override below
        List<CmB2bCollectiveOrder> created = trigger(triggerVO);

        // Override triggerType on created orders to the correct auto-trigger type
        for (CmB2bCollectiveOrder co : created) {
            co.setTriggerType(triggerType);
            co.setUpdateTime(new Date());
            updateById(co);
        }

        log.info("checkAndAutoTrigger: catalogId={} 自动触发集采，triggerType={}，生成集采单数={}", catalogId, triggerType, created.size());
    }

    /** 供应商接单确认：更新集采单为已接单（1），按门店维度拆分集采明细，批量创建发货记录（status=0 待发货）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void supplierConfirm(SupplierConfirmVO vo) {
        // 1. Validate
        CmB2bCollectiveOrder order = getById(vo.getCollectiveOrderId());
        if (order == null) {
            throw new JeecgBootException("集采单不存在");
        }
        if (order.getOrderStatus() != 0) {
            throw new JeecgBootException("只能确认【待接单】状态的集采单");
        }

        // 2. Update order
        Date now = new Date();
        order.setOrderStatus(1);
        order.setConfirmTime(now);
        order.setExpectedDeliveryDate(vo.getExpectedDeliveryDate());
        order.setRemark(vo.getRemark());
        order.setUpdateTime(now);
        updateById(order);

        // 3. Load collective items
        List<CmB2bCollectiveOrderItem> items = collectiveItemMapper.selectByCollectiveOrderId(order.getId());

        // 4. For each collective item, create delivery records per store
        for (CmB2bCollectiveOrderItem item : items) {
            QueryWrapper<CmB2bStoreOrderItem> qw = new QueryWrapper<>();
            qw.eq("collective_item_id", item.getId());
            List<CmB2bStoreOrderItem> storeItems = storeOrderItemMapper.selectList(qw);

            // Group by storeOrderId
            Map<String, List<CmB2bStoreOrderItem>> byOrder = storeItems.stream()
                    .collect(Collectors.groupingBy(CmB2bStoreOrderItem::getStoreOrderId));

            for (Map.Entry<String, List<CmB2bStoreOrderItem>> orderEntry : byOrder.entrySet()) {
                String storeOrderId = orderEntry.getKey();
                List<CmB2bStoreOrderItem> orderItems = orderEntry.getValue();

                CmB2bStoreOrder so = storeOrderMapper.selectById(storeOrderId);
                if (so == null) {
                    log.warn("supplierConfirm: 门店订单不存在，storeOrderId={}", storeOrderId);
                    continue;
                }
                String storeId = so.getStoreId();
                int deliveryQty = orderItems.stream().mapToInt(CmB2bStoreOrderItem::getQuantity).sum();

                CmB2bDelivery delivery = new CmB2bDelivery();
                delivery.setDeliveryNo(OrderNoGenerator.genDeliveryNo());
                delivery.setCollectiveOrderId(order.getId());
                delivery.setCollectiveItemId(item.getId());
                delivery.setStoreId(storeId);
                delivery.setSupplierId(order.getSupplierId());
                delivery.setDeliveryMode(B2bConstants.DELIVERY_MODE_DIRECT);
                delivery.setDeliveryQty(deliveryQty);
                delivery.setStatus(0);
                delivery.setCreateTime(now);
                deliveryMapper.insert(delivery);
            }
        }
    }

    /** 集采单详情；管理员可见按门店分解（storeBreakdown），供应商仅见汇总数量，不含各门店明细。 */
    @Override
    public CollectiveDetailVO detail(String id, boolean isAdmin) {
        CmB2bCollectiveOrder order = getById(id);
        if (order == null) {
            throw new JeecgBootException("集采单不存在");
        }
        List<CmB2bCollectiveOrderItem> items = collectiveItemMapper.selectByCollectiveOrderId(id);

        CollectiveDetailVO vo = new CollectiveDetailVO();
        vo.setId(order.getId());
        vo.setCollectiveNo(order.getCollectiveNo());
        vo.setSupplierId(order.getSupplierId());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setOrderCount(order.getOrderCount());
        vo.setTriggerType(order.getTriggerType());
        vo.setConfirmTime(order.getConfirmTime());
        vo.setExpectedDeliveryDate(order.getExpectedDeliveryDate());

        List<CollectiveDetailVO.ItemVO> itemVOs = items.stream().map(i -> {
            CollectiveDetailVO.ItemVO iv = new CollectiveDetailVO.ItemVO();
            iv.setId(i.getId());
            iv.setProductName(i.getProductName());
            iv.setUnit(i.getUnit());
            iv.setTotalQty(i.getTotalQty());
            iv.setDeliveredQty(i.getDeliveredQty());
            iv.setUnitPrice(i.getUnitPrice());
            iv.setSubtotal(i.getSubtotal());
            return iv;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);

        if (isAdmin) {
            List<CollectiveDetailVO.StoreBreakdownVO> breakdown = new ArrayList<>();
            for (CmB2bCollectiveOrderItem item : items) {
                QueryWrapper<CmB2bStoreOrderItem> qw = new QueryWrapper<>();
                qw.eq("collective_item_id", item.getId());
                List<CmB2bStoreOrderItem> storeItems = storeOrderItemMapper.selectList(qw);
                for (CmB2bStoreOrderItem storeItem : storeItems) {
                    CmB2bStoreOrder so = storeOrderMapper.selectById(storeItem.getStoreOrderId());
                    if (so == null) {
                        continue;
                    }
                    CollectiveDetailVO.StoreBreakdownVO bvo = new CollectiveDetailVO.StoreBreakdownVO();
                    bvo.setStoreId(so.getStoreId());
                    bvo.setStoreName(so.getStoreId());
                    bvo.setCatalogId(item.getCatalogId());
                    bvo.setQuantity(storeItem.getQuantity());
                    bvo.setActualPrice(storeItem.getActualPrice());
                    bvo.setSubtotal(storeItem.getSubtotal());
                    breakdown.add(bvo);
                }
            }
            vo.setStoreBreakdown(breakdown);
        }

        return vo;
    }
}
