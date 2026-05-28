package org.jeecg.b2b.settlement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.settlement.entity.CmB2bStoreSettlement;
import org.jeecg.b2b.settlement.entity.CmB2bSupplierSettlement;
import org.jeecg.b2b.settlement.vo.ProfitSummaryVO;

import java.math.BigDecimal;
import java.util.Date;

public interface ICmB2bSettlementService extends IService<CmB2bStoreSettlement> {

    /**
     * 门店订单完成收货（status=5）时，生成结算单（门店+供应商）和利润记录
     */
    void genSettlement(String storeOrderId, String collectiveOrderId);

    /**
     * 管理员确认向供应商付款
     */
    void paySupplier(String id, BigDecimal actualPaidAmount, String remark);

    /**
     * 分页查询门店结算单（门店端或管理端）
     */
    IPage<CmB2bStoreSettlement> listStoreSettlements(String storeId, Integer status, Page<CmB2bStoreSettlement> page);

    /**
     * 分页查询供应商结算单（供应商端或管理端）
     */
    IPage<CmB2bSupplierSettlement> listSupplierSettlements(String supplierId, Integer status, Page<CmB2bSupplierSettlement> page);

    /**
     * 利润汇总（含每日趋势）
     */
    ProfitSummaryVO profitSummary(Date startTime, Date endTime);
}
