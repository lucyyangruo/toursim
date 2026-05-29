package org.jeecg.b2b.supplier.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierProduct;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierProductService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Api(tags = "B2B-供应商商品档案")
@RestController
@RequestMapping("/b2b/supplier/product")
@Slf4j
public class CmB2bSupplierProductController extends JeecgController<CmB2bSupplierProduct, ICmB2bSupplierProductService> {

    @Autowired
    private ICmB2bSupplierProductService productService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 添加商品
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商添加商品档案")
    @RequiresPermissions("b2b:supplierProduct:add")
    @PostMapping("/add")
    public Result<String> add(@RequestBody CmB2bSupplierProduct product) {
        product.setSupplierId(merchantAccessService.resolveSupplierId(product.getSupplierId()));
        product.setStatus(1);
        product.setCreateTime(new Date());
        productService.save(product);
        return Result.OK("添加成功");
    }

    /**
     * 编辑商品
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商编辑商品档案")
    @RequiresPermissions("b2b:supplierProduct:edit")
    @PutMapping("/edit")
    public Result<String> edit(@RequestBody CmB2bSupplierProduct product) {
        product.setSupplierId(merchantAccessService.resolveSupplierId(product.getSupplierId()));
        product.setUpdateTime(new Date());
        productService.updateById(product);
        return Result.OK("编辑成功");
    }

    /**
     * 分页查询商品列表
     * 预期权限：供应商/管理员
     */
    @ApiOperation(value = "商品档案分页查询")
    @RequiresPermissions("b2b:supplierProduct:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bSupplierProduct>> queryPageList(CmB2bSupplierProduct product,
                                                              @RequestParam(defaultValue = "1") Integer pageNo,
                                                              @RequestParam(defaultValue = "10") Integer pageSize,
                                                              HttpServletRequest req) {
        product.setSupplierId(merchantAccessService.resolveSupplierId(product.getSupplierId()));
        QueryWrapper<CmB2bSupplierProduct> queryWrapper = QueryGenerator.initQueryWrapper(product, req.getParameterMap());
        Page<CmB2bSupplierProduct> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bSupplierProduct> pageList = productService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 删除商品（逻辑删除）
     * 预期权限：供应商
     */
    @ApiOperation(value = "删除供应商商品档案")
    @RequiresPermissions("b2b:supplierProduct:delete")
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable String id) {
        productService.removeById(id);
        return Result.OK("删除成功");
    }
}
