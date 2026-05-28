package org.jeecg.b2b.settlement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrderItem;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderItemMapper;
import org.jeecg.b2b.common.util.OrderNoGenerator;
import org.jeecg.b2b.settlement.entity.CmB2bProfitRecord;
import org.jeecg.b2b.settlement.entity.CmB2bStoreSettlement;
import org.jeecg.b2b.settlement.entity.CmB2bSupplierSettlement;
import org.jeecg.b2b.settlement.mapper.CmB2bProfitRecordMapper;
import org.jeecg.b2b.settlement.mapper.CmB2bStoreSettlementMapper;
import org.jeecg.b2b.settlement.mapper.CmB2bSupplierSettlementMapper;
import org.jeecg.b2b.settlement.service.ICmB2bSettlementService;
import org.jeecg.b2b.settlement.vo.ProfitSummaryVO;
import org.jeecg.b2b.settlement.vo.ProfitTrendVO;
import org.jeecg.b2b.store.entity.CmB2bStoreOrder;
import org.jeecg.b2b.store.entity.CmB2bStoreOrderItem;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderItemMapper;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderMapper;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class CmB2bSettlementServiceImpl
        extends ServiceImpl<CmB2bStoreSettlementMapper, CmB2bStoreSettlement>
        implements ICmB2bSettlementService {

    @Autowired
    private CmB2bStoreSettlementMapper storeSettlementMapper;
    @Autowired
    private CmB2bSupplierSettlementMapper supplierSettlementMapper;
    @Autowired
    private CmB2bProfitRecordMapper profitRecordMapper;
    @Autowired
    private CmB2bStoreOrderMapper storeOrderMapper;
    @Autowired
    private CmB2bStoreOrderItemMapper storeOrderItemMapper;
    @Autowired
    private CmB2bCollectiveOrderItemMapper collectiveOrderItemMapper;

    /**
     * 全部收货后自动生成结算单。
     * 门店结算单按目录价口径计算；若有集采单，同时生成供应商结算单（按报价价口径）和平台利润记录。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void genSettlement(String storeOrderId, String collectiveOrderId) {
        // 1. 查询门店订单
        CmB2bStoreOrder storeOrder = storeOrderMapper.selectById(storeOrderId);
        if (storeOrder == null) {
            throw new JeecgBootException("门店订单不存在：" + storeOrderId);
        }

        // 2. 查询门店订单明细
        List<CmB2bStoreOrderItem> storeItems = storeOrderItemMapper.selectByOrderId(storeOrderId);

        // 3. 计算门店结算金额
        BigDecimal settlementAmount = storeItems.stream()
                .map(CmB2bStoreOrderItem::getSubtotal)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal commissionAmount = BigDecimal.ZERO; // V1 简化：佣金暂为0
        BigDecimal totalPayable = settlementAmount.add(commissionAmount);

        // 4. 生成门店结算单
        Date now = new Date();
        CmB2bStoreSettlement storeSettlement = new CmB2bStoreSettlement()
                .setSettlementNo(OrderNoGenerator.genStoreSettlementNo())
                .setStoreId(storeOrder.getStoreId())
                .setStoreOrderId(storeOrderId)
                .setCollectiveOrderId(collectiveOrderId)
                .setSettlementAmount(settlementAmount)
                .setCommissionAmount(commissionAmount)
                .setTotalPayable(totalPayable)
                .setPaidAmount(totalPayable) // V1: 门店已付款即视为已结算
                .setStatus(1)              // 1=已结算
                .setSettleTime(now)
                .setCreateTime(now)
                .setUpdateTime(now);
        // V1: no idempotency guard — repeated calls (e.g. on retry) create duplicate settlement
        // records. Add a unique index on store_order_id before going to production.
        save(storeSettlement);

        // 5. 若有集采单，生成供应商结算单 + 利润记录
        if (collectiveOrderId != null && !collectiveOrderId.isEmpty()) {
            // a. 查询集采单明细
            List<CmB2bCollectiveOrderItem> collectiveItems =
                    collectiveOrderItemMapper.selectByCollectiveOrderId(collectiveOrderId);

            // b. 计算供应商结算金额 = SUM(unitPrice × totalQty)
            BigDecimal supplierSettlementAmount = collectiveItems.stream()
                    .map(item -> {
                        BigDecimal price = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
                        int qty = item.getTotalQty() != null ? item.getTotalQty() : 0;
                        return price.multiply(BigDecimal.valueOf(qty));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // c. 取第一条明细的 supplierId
            String supplierId = collectiveItems.isEmpty() ? null : collectiveItems.get(0).getSupplierId();

            // d. 生成供应商结算单
            CmB2bSupplierSettlement supplierSettlement = new CmB2bSupplierSettlement()
                    .setSettlementNo(OrderNoGenerator.genSupplierSettlementNo())
                    .setSupplierId(supplierId)
                    .setCollectiveOrderId(collectiveOrderId)
                    .setSettlementAmount(supplierSettlementAmount)
                    .setPaidAmount(BigDecimal.ZERO)
                    .setStatus(0) // 0=待付款
                    .setCreateTime(now)
                    .setUpdateTime(now);
            supplierSettlementMapper.insert(supplierSettlement);

            // e. 生成利润记录
            BigDecimal grossProfit = totalPayable.subtract(supplierSettlementAmount);
            BigDecimal profitRate;
            if (totalPayable.compareTo(BigDecimal.ZERO) > 0) {
                profitRate = grossProfit.divide(totalPayable, 4, RoundingMode.HALF_UP);
            } else {
                profitRate = BigDecimal.ZERO;
            }

            CmB2bProfitRecord profitRecord = new CmB2bProfitRecord()
                    .setCollectiveOrderId(collectiveOrderId)
                    .setStoreSettlementTotal(totalPayable)
                    .setSupplierSettlementTotal(supplierSettlementAmount)
                    .setCommissionTotal(commissionAmount)
                    .setGrossProfit(grossProfit)
                    .setProfitRate(profitRate)
                    .setCalcTime(now)
                    .setCreateTime(now);
            profitRecordMapper.insert(profitRecord);

            log.info("[B2B结算] 生成完成 storeOrderId={}, collectiveOrderId={}, storeSettlementNo={}, supplierSettlementNo={}",
                    storeOrderId, collectiveOrderId,
                    storeSettlement.getSettlementNo(), supplierSettlement.getSettlementNo());
        } else {
            log.warn("[B2B结算] collectiveOrderId 为空，跳过供应商结算单和利润记录生成，storeOrderId={}", storeOrderId);
        }
    }

    /** 平台确认向供应商付款，更新状态为已付款（1），记录实付金额和结算时间。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySupplier(String id, BigDecimal actualPaidAmount, String remark) {
        CmB2bSupplierSettlement settlement = supplierSettlementMapper.selectById(id);
        if (settlement == null || settlement.getStatus() != 0) {
            throw new JeecgBootException("结算单不存在或状态不允许付款");
        }

        Date now = new Date();
        settlement.setStatus(1)
                .setPaidAmount(actualPaidAmount)
                .setSettleTime(now)
                .setRemark(remark)
                .setUpdateTime(now);
        supplierSettlementMapper.updateById(settlement);

        log.info("[B2B结算] 供应商付款确认，settlementId={}, amount={}", id, actualPaidAmount);
    }

    /** 门店结算单分页列表，可按 storeId 和 status 过滤，按创建时间降序。 */
    @Override
    public IPage<CmB2bStoreSettlement> listStoreSettlements(String storeId, Integer status, Page<CmB2bStoreSettlement> page) {
        QueryWrapper<CmB2bStoreSettlement> qw = new QueryWrapper<>();
        if (storeId != null && !storeId.isEmpty()) {
            qw.eq("store_id", storeId);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");
        return this.page(page, qw);
    }

    /** 供应商结算单分页列表，可按 supplierId 和 status 过滤，按创建时间降序。 */
    @Override
    public IPage<CmB2bSupplierSettlement> listSupplierSettlements(String supplierId, Integer status, Page<CmB2bSupplierSettlement> page) {
        QueryWrapper<CmB2bSupplierSettlement> qw = new QueryWrapper<>();
        if (supplierId != null && !supplierId.isEmpty()) {
            qw.eq("supplier_id", supplierId);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");
        return supplierSettlementMapper.selectPage(page, qw);
    }

    /** 汇总指定时间范围内的利润数据，含总毛利、平均利润率和按日趋势列表；无数据时返回全零 VO。 */
    @Override
    public ProfitSummaryVO profitSummary(Date startTime, Date endTime) {
        // 1. 查询汇总数据
        ProfitSummaryVO summaryVO = profitRecordMapper.selectSummary(startTime, endTime);

        // 2. 若无数据，返回空对象
        if (summaryVO == null) {
            summaryVO = new ProfitSummaryVO();
            summaryVO.setTotalOrders(0L);
            summaryVO.setTotalStoreAmount(BigDecimal.ZERO);
            summaryVO.setTotalSupplierAmount(BigDecimal.ZERO);
            summaryVO.setTotalCommission(BigDecimal.ZERO);
            summaryVO.setTotalGrossProfit(BigDecimal.ZERO);
            summaryVO.setAvgProfitRate(BigDecimal.ZERO);
            summaryVO.setTrend(Collections.emptyList());
            return summaryVO;
        }

        // 3. 查询每日趋势
        List<ProfitTrendVO> trendList = profitRecordMapper.selectTrend(startTime, endTime);
        summaryVO.setTrend(trendList != null ? trendList : Collections.emptyList());

        return summaryVO;
    }
}
