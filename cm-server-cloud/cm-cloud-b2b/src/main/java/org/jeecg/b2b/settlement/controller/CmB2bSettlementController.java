package org.jeecg.b2b.settlement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bDisplayNameService;
import org.jeecg.b2b.settlement.entity.CmB2bProfitRecord;
import org.jeecg.b2b.settlement.entity.CmB2bStoreSettlement;
import org.jeecg.b2b.settlement.entity.CmB2bSupplierSettlement;
import org.jeecg.b2b.settlement.mapper.CmB2bProfitRecordMapper;
import org.jeecg.b2b.settlement.service.ICmB2bSettlementService;
import org.jeecg.b2b.settlement.vo.ProfitSummaryVO;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

@Api(tags = "B2B-结算与利润")
@RestController
@RequestMapping("/b2b")
@Slf4j
public class CmB2bSettlementController {

    @Autowired
    private ICmB2bSettlementService settlementService;

    @Autowired
    private CmB2bProfitRecordMapper profitRecordMapper;

    @Autowired
    private B2bDisplayNameService displayNameService;

    /**
     * 门店结算单列表
     * 预期权限：管理员/门店
     */
    @ApiOperation(value = "门店结算单列表")
    @RequiresPermissions("b2b:settlement:storeList")
    @GetMapping("/settlement/store/list")
    public Result<IPage<CmB2bStoreSettlement>> storeList(
            @RequestParam(required = false) String storeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CmB2bStoreSettlement> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStoreSettlement> pageList = settlementService.listStoreSettlements(storeId, status, page);
        displayNameService.enrichStoreSettlementPage(pageList);
        return Result.OK(pageList);
    }

    /**
     * 供应商结算单列表
     * 预期权限：管理员/供应商
     */
    @ApiOperation(value = "供应商结算单列表")
    @RequiresPermissions("b2b:settlement:supplierList")
    @GetMapping("/settlement/supplier/list")
    public Result<IPage<CmB2bSupplierSettlement>> supplierList(
            @RequestParam(required = false) String supplierId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CmB2bSupplierSettlement> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bSupplierSettlement> pageList = settlementService.listSupplierSettlements(supplierId, status, page);
        displayNameService.enrichSupplierSettlementPage(pageList);
        return Result.OK(pageList);
    }

    /**
     * 确认付款给供应商
     * 预期权限：管理员
     */
    @ApiOperation(value = "确认付款给供应商")
    @RequiresPermissions("b2b:settlement:supplierPay")
    @PutMapping("/settlement/supplier/pay/{id}")
    public Result<String> paySupplier(
            @PathVariable String id,
            @RequestParam BigDecimal actualPaidAmount,
            @RequestParam(required = false) String remark) {
        settlementService.paySupplier(id, actualPaidAmount, remark);
        return Result.OK("付款确认成功");
    }

    /**
     * 利润明细列表（按集采单维度）
     * 预期权限：管理员
     */
    @ApiOperation(value = "利润明细列表")
    @RequiresPermissions("b2b:settlement:profitList")
    @GetMapping("/profit/list")
    public Result<IPage<CmB2bProfitRecord>> profitList(
            @RequestParam(required = false) String collectiveOrderId,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CmB2bProfitRecord> page = new Page<>(pageNo, pageSize);
        QueryWrapper<CmB2bProfitRecord> qw = new QueryWrapper<>();
        if (collectiveOrderId != null && !collectiveOrderId.isEmpty()) {
            qw.eq("collective_order_id", collectiveOrderId);
        }
        qw.orderByDesc("calc_time");
        IPage<CmB2bProfitRecord> pageList = profitRecordMapper.selectPage(page, qw);
        displayNameService.enrichProfitRecordPage(pageList);
        return Result.OK(pageList);
    }

    /**
     * 利润汇总统计
     * 预期权限：管理员
     */
    @ApiOperation(value = "利润汇总统计")
    @RequiresPermissions("b2b:settlement:profitSummary")
    @GetMapping("/profit/summary")
    public Result<ProfitSummaryVO> profitSummary(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        return Result.OK(settlementService.profitSummary(startTime, endTime));
    }
}
