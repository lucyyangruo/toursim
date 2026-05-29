package org.jeecg.b2b.supplier.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierWarehouse;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierWarehouseService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Api(tags = "B2B-供应商仓库管理")
@RestController
@RequestMapping("/b2b/supplier/warehouse")
@Slf4j
public class CmB2bSupplierWarehouseController extends JeecgController<CmB2bSupplierWarehouse, ICmB2bSupplierWarehouseService> {

    @Autowired
    private ICmB2bSupplierWarehouseService warehouseService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 添加仓库
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商添加仓库")
    @RequiresPermissions("b2b:supplierWarehouse:add")
    @PostMapping("/add")
    public Result<String> add(@RequestBody CmB2bSupplierWarehouse warehouse) {
        warehouse.setSupplierId(merchantAccessService.resolveSupplierId(warehouse.getSupplierId()));
        warehouse.setStatus(1);
        warehouse.setCreateTime(new Date());
        warehouseService.save(warehouse);
        return Result.OK("添加成功");
    }

    /**
     * 编辑仓库
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商编辑仓库")
    @RequiresPermissions("b2b:supplierWarehouse:edit")
    @PutMapping("/edit")
    public Result<String> edit(@RequestBody CmB2bSupplierWarehouse warehouse) {
        warehouse.setSupplierId(merchantAccessService.resolveSupplierId(warehouse.getSupplierId()));
        warehouse.setUpdateTime(new Date());
        warehouseService.updateById(warehouse);
        return Result.OK("编辑成功");
    }

    /**
     * 分页查询仓库列表
     * 预期权限：供应商/管理员
     */
    @ApiOperation(value = "仓库列表分页查询")
    @RequiresPermissions("b2b:supplierWarehouse:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bSupplierWarehouse>> queryPageList(CmB2bSupplierWarehouse warehouse,
                                                                @RequestParam(defaultValue = "1") Integer pageNo,
                                                                @RequestParam(defaultValue = "10") Integer pageSize,
                                                                HttpServletRequest req) {
        warehouse.setSupplierId(merchantAccessService.resolveSupplierId(warehouse.getSupplierId()));
        QueryWrapper<CmB2bSupplierWarehouse> queryWrapper = QueryGenerator.initQueryWrapper(warehouse, req.getParameterMap());
        Page<CmB2bSupplierWarehouse> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bSupplierWarehouse> pageList = warehouseService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 删除仓库（逻辑删除）
     * 预期权限：供应商
     */
    @ApiOperation(value = "删除仓库")
    @RequiresPermissions("b2b:supplierWarehouse:delete")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable String id) {
        warehouseService.removeById(id);
        return Result.OK("删除成功");
    }
}
