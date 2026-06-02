package org.jeecg.b2b.store.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.entity.CmB2bStoreProduct;
import org.jeecg.b2b.store.entity.CmB2bStoreStock;
import org.jeecg.b2b.store.service.ICmB2bStoreProductService;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.store.service.ICmB2bStoreStockService;
import org.jeecg.b2b.store.vo.StoreApplyVO;
import org.jeecg.b2b.store.vo.StoreReviewVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Api(tags = "B2B-门店管理")
@RestController
@RequestMapping("/b2b/store")
@Slf4j
public class CmB2bStoreController extends JeecgController<CmB2bStore, ICmB2bStoreService> {

    @Autowired
    private ICmB2bStoreService storeService;

    @Autowired
    private ICmB2bStoreProductService storeProductService;

    @Autowired
    private ICmB2bStoreStockService storeStockService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 门店申请入驻（登录用户）
     * 预期权限：已登录用户
     */
    @ApiOperation(value = "门店申请入驻")
    @RequiresPermissions("b2b:store:apply")
    @PostMapping("/apply")
    public Result<Map<String, Object>> apply(@RequestBody StoreApplyVO vo) {
        Map<String, Object> result = storeService.apply(vo);
        return Result.OK(result);
    }

    /**
     * 分页查询门店列表
     * 预期权限：管理员
     */
    @ApiOperation(value = "门店列表分页查询")
    @RequiresPermissions("b2b:store:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bStore>> queryPageList(CmB2bStore store,
                                                    @RequestParam(defaultValue = "1") Integer pageNo,
                                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {
        QueryWrapper<CmB2bStore> queryWrapper = QueryGenerator.initQueryWrapper(store, req.getParameterMap());
        Page<CmB2bStore> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStore> pageList = storeService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 查询门店详情
     * 预期权限：管理员/门店本人
     */
    @ApiOperation(value = "门店详情")
    @RequiresPermissions("b2b:store:detail")
    @GetMapping("/{id}")
    public Result<CmB2bStore> detail(@PathVariable String id) {
        merchantAccessService.resolveStoreId(id);
        CmB2bStore store = storeService.getById(id);
        if (store == null) {
            return Result.error("门店不存在");
        }
        return Result.OK(store);
    }

    /**
     * 审核门店入驻申请
     * 预期权限：管理员
     */
    @ApiOperation(value = "审核门店入驻申请")
    @RequiresPermissions("b2b:store:review")
    @PutMapping("/review")
    public Result<Map<String, Object>> review(@RequestBody StoreReviewVO vo) {
        Map<String, Object> result = storeService.review(vo);
        return Result.OK("审核完成", result);
    }

    /**
     * 变更门店状态（启用/停用）
     * 预期权限：管理员
     */
    @ApiOperation(value = "变更门店状态（1=启用 3=停用）")
    @RequiresPermissions("b2b:store:status")
    @PutMapping("/status")
    public Result<String> changeStatus(@RequestParam String id,
                                       @RequestParam Integer status,
                                       @RequestParam(required = false) String remark) {
        storeService.changeStatus(id, status, remark);
        return Result.OK("状态变更成功");
    }

    /**
     * 门店库存列表（门店视角）
     * 预期权限：门店
     */
    @ApiOperation(value = "门店库存列表")
    @RequiresPermissions("b2b:store:stock:list")
    @GetMapping("/stock/list")
    public Result<IPage<CmB2bStoreStock>> stockList(CmB2bStoreStock stock,
                                                     @RequestParam(defaultValue = "1") Integer pageNo,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        String storeId = merchantAccessService.resolveStoreId(stock.getStoreId());
        stock.setStoreId(storeId);
        QueryWrapper<CmB2bStoreStock> queryWrapper = QueryGenerator.initQueryWrapper(stock, req.getParameterMap());
        Page<CmB2bStoreStock> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStoreStock> pageList = storeStockService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 门店商品档案列表（门店视角）
     * 预期权限：门店
     */
    @ApiOperation(value = "门店商品档案列表")
    @RequiresPermissions("b2b:store:product:list")
    @GetMapping("/product/list")
    public Result<IPage<CmB2bStoreProduct>> productList(CmB2bStoreProduct product,
                                                         @RequestParam(defaultValue = "1") Integer pageNo,
                                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                                         HttpServletRequest req) {
        String storeId = merchantAccessService.resolveStoreId(product.getStoreId());
        product.setStoreId(storeId);
        QueryWrapper<CmB2bStoreProduct> queryWrapper = QueryGenerator.initQueryWrapper(product, req.getParameterMap());
        Page<CmB2bStoreProduct> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStoreProduct> pageList = storeProductService.page(page, queryWrapper);
        return Result.OK(pageList);
    }
}
