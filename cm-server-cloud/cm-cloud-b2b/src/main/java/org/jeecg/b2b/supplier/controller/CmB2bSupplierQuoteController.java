package org.jeecg.b2b.supplier.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierQuoteService;
import org.jeecg.b2b.supplier.vo.QuoteSubmitVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Api(tags = "B2B-供应商报价管理")
@RestController
@RequestMapping("/b2b/supplier/quote")
@Slf4j
public class CmB2bSupplierQuoteController extends JeecgController<CmB2bSupplierQuote, ICmB2bSupplierQuoteService> {

    @Autowired
    private ICmB2bSupplierQuoteService quoteService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 供应商提交报价（含阶梯）
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商提交报价单（含阶梯）")
    @RequiresPermissions("b2b:supplierQuote:submit")
    @PostMapping("/submit")
    public Result<Map<String, Object>> submit(@RequestBody QuoteSubmitVO vo) {
        vo.setSupplierId(merchantAccessService.resolveSupplierId(vo.getSupplierId()));
        Map<String, Object> result = quoteService.submit(vo);
        return Result.OK("报价提交成功，等待平台审核", result);
    }

    /**
     * 查询报价列表（含阶梯）
     * 预期权限：供应商/管理员
     */
    @ApiOperation(value = "查询报价单列表（含阶梯）")
    @RequiresPermissions("b2b:supplierQuote:list")
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String supplierId,
                                                   @RequestParam(required = false) Integer status) {
        supplierId = merchantAccessService.resolveSupplierId(supplierId);
        List<Map<String, Object>> result = quoteService.listWithTiers(supplierId, status);
        return Result.OK(result);
    }

    /**
     * 平台审核报价单
     * 预期权限：管理员
     */
    @ApiOperation(value = "平台审核报价单（1=通过 2=拒绝）")
    @RequiresPermissions("b2b:supplierQuote:review")
    @PutMapping("/review")
    public Result<String> review(@RequestParam String id,
                                 @RequestParam Integer status,
                                 @RequestParam(required = false) String reviewRemark) {
        quoteService.review(id, status, reviewRemark);
        return Result.OK("审核完成");
    }

    /**
     * 平台撤回已生效报价单
     * 预期权限：管理员
     */
    @ApiOperation(value = "平台撤回已生效报价单")
    @RequiresPermissions("b2b:supplierQuote:review")
    @PutMapping("/admin/withdraw/{id}")
    public Result<String> adminWithdraw(@PathVariable String id,
                                        @RequestParam(required = false) String reviewRemark) {
        quoteService.adminWithdraw(id, reviewRemark);
        return Result.OK("报价已撤回");
    }

    /**
     * 供应商撤回报价（仅限待审核状态）
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商撤回待审报价单")
    @RequiresPermissions("b2b:supplierQuote:withdraw")
    @PutMapping("/withdraw/{id}")
    public Result<String> withdraw(@PathVariable String id) {
        quoteService.withdraw(id);
        return Result.OK("报价已撤回");
    }
}
