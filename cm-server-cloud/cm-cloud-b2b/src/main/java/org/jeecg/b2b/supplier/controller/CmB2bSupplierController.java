package org.jeecg.b2b.supplier.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;
import org.jeecg.b2b.supplier.vo.SupplierApplyVO;
import org.jeecg.b2b.supplier.vo.SupplierReviewVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Api(tags = "B2B-供应商管理")
@RestController
@RequestMapping("/b2b/supplier")
@Slf4j
public class CmB2bSupplierController extends JeecgController<CmB2bSupplier, ICmB2bSupplierService> {

    @Autowired
    private ICmB2bSupplierService supplierService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 供应商申请入驻（登录用户）
     * 预期权限：已登录用户
     */
    @ApiOperation(value = "供应商申请入驻")
    @RequiresPermissions("b2b:supplier:apply")
    @PostMapping("/apply")
    public Result<Map<String, Object>> applySupplier(@RequestBody SupplierApplyVO vo) {
        Map<String, Object> result = supplierService.apply(vo);
        return Result.OK(result);
    }

    /**
     * 分页查询供应商列表
     * 预期权限：管理员
     */
    @ApiOperation(value = "供应商列表分页查询")
    @RequiresPermissions("b2b:supplier:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bSupplier>> queryPageList(CmB2bSupplier supplier,
                                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                                       HttpServletRequest req) {
        QueryWrapper<CmB2bSupplier> queryWrapper = QueryGenerator.initQueryWrapper(supplier, req.getParameterMap());
        Page<CmB2bSupplier> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bSupplier> pageList = supplierService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 查询供应商详情
     * 预期权限：管理员/供应商本人
     */
    @ApiOperation(value = "供应商详情")
    @RequiresPermissions("b2b:supplier:detail")
    @GetMapping("/{id}")
    public Result<CmB2bSupplier> detail(@PathVariable String id) {
        merchantAccessService.resolveSupplierId(id);
        CmB2bSupplier supplier = supplierService.getById(id);
        if (supplier == null) {
            return Result.error("供应商不存在");
        }
        return Result.OK(supplier);
    }

    /**
     * 审核供应商入驻申请
     * 预期权限：管理员
     */
    @ApiOperation(value = "审核供应商入驻申请")
    @RequiresPermissions("b2b:supplier:review")
    @PutMapping("/review")
    public Result<Map<String, Object>> review(@RequestBody SupplierReviewVO vo) {
        Map<String, Object> result = supplierService.review(vo);
        return Result.OK("审核完成", result);
    }

    /**
     * 供应商自主更新信息
     * 预期权限：供应商本人
     */
    @ApiOperation(value = "供应商更新自身信息")
    @RequiresPermissions("b2b:supplier:update")
    @PutMapping("/update")
    public Result<String> update(@RequestBody CmB2bSupplier supplier) {
        merchantAccessService.resolveSupplierId(supplier.getId());
        supplierService.updateById(supplier);
        return Result.OK("更新成功");
    }

    /**
     * 变更供应商状态（启用/停用）
     * 预期权限：管理员
     */
    @ApiOperation(value = "变更供应商状态（1=通过 3=停用）")
    @RequiresPermissions("b2b:supplier:status")
    @PutMapping("/status")
    public Result<String> changeStatus(@RequestParam String id,
                                       @RequestParam Integer status,
                                       @RequestParam(required = false) String remark) {
        supplierService.changeStatus(id, status, remark);
        return Result.OK("状态变更成功");
    }
}
