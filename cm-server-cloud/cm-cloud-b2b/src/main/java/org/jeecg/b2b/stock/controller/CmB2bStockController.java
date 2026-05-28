package org.jeecg.b2b.stock.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bDisplayNameService;
import org.jeecg.b2b.stock.entity.CmB2bStockLog;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;
import org.jeecg.b2b.stock.service.ICmB2bStockService;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "B2B-库存管理")
@RestController
@RequestMapping("/b2b/stock")
@Slf4j
public class CmB2bStockController {

    @Autowired
    private ICmB2bStockService stockService;

    @Autowired
    private B2bDisplayNameService displayNameService;

    /**
     * 供应商申报补货
     * 预期权限：供应商
     */
    @ApiOperation(value = "供应商申报补货")
    @RequiresPermissions("b2b:stock:replenish")
    @PostMapping("/replenish")
    public Result<String> replenish(@RequestBody Map<String, Object> body) {
        String supplierId = (String) body.get("supplierId");
        String productId = (String) body.get("productId");
        String warehouseId = (String) body.get("warehouseId");
        int qty = Integer.parseInt(String.valueOf(body.get("qty")));
        String remark = (String) body.get("remark");
        stockService.replenish(supplierId, productId, warehouseId, qty, remark);
        return Result.OK("补货申报成功");
    }

    /**
     * 查询供应商库存列表
     * 预期权限：供应商/管理员
     */
    @ApiOperation(value = "查询供应商库存列表")
    @RequiresPermissions("b2b:stock:supplierList")
    @GetMapping("/supplier/list")
    public Result<IPage<CmB2bSupplierStock>> supplierList(CmB2bSupplierStock query,
                                                           @RequestParam(defaultValue = "1") Integer pageNo,
                                                           @RequestParam(defaultValue = "10") Integer pageSize) {
        QueryWrapper<CmB2bSupplierStock> qw = new QueryWrapper<>();
        if (query.getSupplierId() != null && !query.getSupplierId().isEmpty()) {
            qw.eq("supplier_id", query.getSupplierId());
        }
        if (query.getProductId() != null && !query.getProductId().isEmpty()) {
            qw.eq("product_id", query.getProductId());
        }
        qw.orderByDesc("update_time");
        Page<CmB2bSupplierStock> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bSupplierStock> pageList = stockService.page(page, qw);
        displayNameService.enrichSupplierStockPage(pageList);
        return Result.OK(pageList);
    }

    /**
     * 更新库存预警阈值
     * 预期权限：供应商/管理员
     */
    @ApiOperation(value = "更新库存预警阈值")
    @RequiresPermissions("b2b:stock:alertQty")
    @PutMapping("/alert-qty")
    public Result<String> updateAlertQty(@RequestBody Map<String, Object> body) {
        String supplierId = (String) body.get("supplierId");
        String productId = (String) body.get("productId");
        int alertQty = Integer.parseInt(String.valueOf(body.get("alertQty")));
        stockService.updateAlertQty(supplierId, productId, alertQty);
        return Result.OK("预警阈值更新成功");
    }

    /**
     * 查询库存变动日志
     * 预期权限：管理员
     */
    @ApiOperation(value = "查询库存变动日志（分页）")
    @RequiresPermissions("b2b:stock:log")
    @GetMapping("/log")
    public Result<IPage<CmB2bStockLog>> stockLog(@RequestParam(required = false) String supplierId,
                                                   @RequestParam(required = false) String productId,
                                                   @RequestParam(defaultValue = "1") Integer pageNo,
                                                   @RequestParam(defaultValue = "20") Integer pageSize) {
        Page<CmB2bStockLog> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStockLog> pageList = stockService.queryStockLog(supplierId, productId, page);
        displayNameService.enrichStockLogPage(pageList);
        return Result.OK(pageList);
    }
}
