package org.jeecg.b2b.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.collective.service.ICmB2bCollectiveOrderService;
import org.jeecg.b2b.payment.entity.CmB2bPayment;
import org.jeecg.b2b.payment.mapper.CmB2bPaymentMapper;
import org.jeecg.b2b.payment.service.ICmB2bPaymentService;
import org.jeecg.b2b.payment.vo.ManualConfirmVO;
import org.jeecg.b2b.payment.vo.PaymentPendingVO;
import org.jeecg.b2b.payment.vo.PaymentQueryVO;
import org.jeecg.b2b.store.entity.CmB2bStoreOrder;
import org.jeecg.b2b.store.entity.CmB2bStoreOrderItem;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderItemMapper;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderMapper;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ManualB2bPaymentServiceImpl extends ServiceImpl<CmB2bPaymentMapper, CmB2bPayment>
        implements ICmB2bPaymentService {

    @Autowired
    private CmB2bStoreOrderMapper storeOrderMapper;
    @Autowired
    private CmB2bStoreOrderItemMapper storeOrderItemMapper;
    @Autowired
    private ICmB2bCollectiveOrderService collectiveOrderService;

    /** 从门店订单创建支付记录，金额同步自订单总额，初始状态为待支付（0）；同一订单已存在待支付记录时直接返回（幂等）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmB2bPayment createPayment(String storeOrderId) {
        CmB2bStoreOrder order = storeOrderMapper.selectById(storeOrderId);
        if (order == null) {
            throw new JeecgBootException("订单不存在：" + storeOrderId);
        }

        // 幂等：若已存在待支付记录则直接返回
        QueryWrapper<CmB2bPayment> qw = new QueryWrapper<>();
        qw.eq("store_order_id", storeOrderId).eq("payment_status", 0);
        CmB2bPayment existing = getOne(qw, false);
        if (existing != null) {
            return existing;
        }

        CmB2bPayment payment = new CmB2bPayment()
                .setStoreOrderId(storeOrderId)
                .setStoreId(order.getStoreId())
                .setPaymentAmount(order.getTotalAmount())
                .setTradeNo(order.getOrderNo())
                .setPaymentMethod("OFFLINE")
                .setPaymentStatus(0)
                .setCreateTime(new Date());
        save(payment);

        // 回填订单的支付记录ID
        CmB2bStoreOrder update = new CmB2bStoreOrder()
                .setId(storeOrderId)
                .setPaymentId(payment.getId())
                .setUpdateTime(new Date());
        storeOrderMapper.updateById(update);

        return payment;
    }

    /**
     * 人工确认收款。
     * 更新支付状态为已支付（1），更新订单为已支付待集采（1），并对每个关联商品检查是否满足自动触发集采条件。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> manualConfirm(ManualConfirmVO vo) {
        CmB2bPayment payment = getById(vo.getPaymentId());
        if (payment == null) {
            throw new JeecgBootException("支付记录不存在：" + vo.getPaymentId());
        }
        if (payment.getPaymentStatus() != 0) {
            throw new JeecgBootException("该支付记录状态不是待支付，当前状态：" + payment.getPaymentStatus());
        }

        // 更新支付记录
        Date now = new Date();
        payment.setPaymentStatus(1)
                .setActualAmount(vo.getActualAmount())
                .setConfirmBy(vo.getConfirmBy())
                .setPaidTime(now)
                .setRemark(vo.getRemark())
                .setUpdateTime(now);
        updateById(payment);

        // 更新订单状态：已支付待集采
        CmB2bStoreOrder orderUpdate = new CmB2bStoreOrder()
                .setId(payment.getStoreOrderId())
                .setOrderStatus(1)
                .setPaidAmount(vo.getActualAmount())
                .setPaymentTime(now)
                .setPaymentId(payment.getId())
                .setUpdateTime(now);
        storeOrderMapper.updateById(orderUpdate);

        // Phase 5: 检查是否满足集采自动触发条件
        List<CmB2bStoreOrderItem> orderItems = storeOrderItemMapper.selectByOrderId(payment.getStoreOrderId());
        orderItems.stream()
                .map(CmB2bStoreOrderItem::getCatalogId)
                .filter(cid -> cid != null && !cid.isEmpty())
                .distinct()
                .forEach(catalogId -> {
                    try {
                        collectiveOrderService.checkAndAutoTrigger(catalogId);
                    } catch (Exception e) {
                        log.warn("[B2B支付] checkAndAutoTrigger 异常，catalogId={}，msg={}", catalogId, e.getMessage());
                    }
                });

        Map<String, Object> result = new HashMap<>();
        result.put("paymentStatus", 1);
        result.put("orderStatus", 1);
        result.put("collectiveTriggerChecked", true);
        return result;
    }

    /** 按订单号（orderNo）查询对应的最新支付记录。 */
    @Override
    public CmB2bPayment queryByOrderNo(String orderNo) {
        // 通过 orderNo 查门店订单，再找支付记录
        QueryWrapper<CmB2bStoreOrder> orderQw = new QueryWrapper<>();
        orderQw.eq("order_no", orderNo).eq("del_flag", 0);
        CmB2bStoreOrder order = storeOrderMapper.selectOne(orderQw);
        if (order == null) {
            throw new JeecgBootException("订单不存在：" + orderNo);
        }

        QueryWrapper<CmB2bPayment> payQw = new QueryWrapper<>();
        payQw.eq("store_order_id", order.getId()).orderByDesc("create_time").last("LIMIT 1");
        return getOne(payQw, false);
    }

    /** 待确认收款分页列表（payment_status=0），按创建时间升序，越早的越优先处理。 */
    @Override
    public IPage<PaymentPendingVO> pendingList(PaymentQueryVO query, Page<PaymentPendingVO> page) {
        // 查 payment_status=0 的记录，按 create_time 升序（越早越优先处理）
        QueryWrapper<CmB2bPayment> qw = new QueryWrapper<>();
        qw.eq("payment_status", 0);
        if (StringUtils.hasText(query.getStoreId())) {
            qw.eq("store_id", query.getStoreId());
        }
        if (StringUtils.hasText(query.getStartDate())) {
            qw.ge("create_time", query.getStartDate() + " 00:00:00");
        }
        if (StringUtils.hasText(query.getEndDate())) {
            qw.le("create_time", query.getEndDate() + " 23:59:59");
        }
        qw.orderByAsc("create_time");

        Page<CmB2bPayment> paymentPage = new Page<>(page.getCurrent(), page.getSize());
        IPage<CmB2bPayment> rawPage = page(paymentPage, qw);

        // 转换为 PaymentPendingVO
        List<PaymentPendingVO> voList = new ArrayList<>();
        for (CmB2bPayment p : rawPage.getRecords()) {
            PaymentPendingVO vo = new PaymentPendingVO();
            vo.setPaymentId(p.getId());
            vo.setTradeNo(p.getTradeNo());
            vo.setStoreOrderId(p.getStoreOrderId());
            vo.setOrderNo(p.getTradeNo()); // tradeNo = orderNo（创建时设为订单号）
            vo.setStoreId(p.getStoreId());
            vo.setPaymentAmount(p.getPaymentAmount());
            vo.setPaymentMethod(p.getPaymentMethod());
            vo.setCreateTime(p.getCreateTime());
            voList.add(vo);
        }

        Page<PaymentPendingVO> result = new Page<>(rawPage.getCurrent(), rawPage.getSize(), rawPage.getTotal());
        result.setRecords(voList);
        return result;
    }
}
