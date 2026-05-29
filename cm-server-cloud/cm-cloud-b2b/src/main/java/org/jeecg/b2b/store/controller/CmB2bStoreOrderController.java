package org.jeecg.b2b.store.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.store.entity.CmB2bStoreOrder;
import org.jeecg.b2b.store.service.ICmB2bStoreOrderService;
import org.jeecg.b2b.store.vo.ConfirmReceiveVO;
import org.jeecg.b2b.store.vo.StoreOrderCreateVO;
import org.jeecg.b2b.store.vo.StoreOrderDetailVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "B2B-门店订单")
@RestController
@RequestMapping("/b2b/store/order")
@Slf4j
public class CmB2bStoreOrderController extends JeecgController<CmB2bStoreOrder, ICmB2bStoreOrderService> {

    @Autowired
    private ICmB2bStoreOrderService storeOrderService;

    @Autowired
    private B2bMerchantAccessService merchantAccessService;

    /**
     * 门店下单
     * 预期权限：门店
     */
    @ApiOperation(value = "门店下单")
    @RequiresPermissions("b2b:storeOrder:create")
    @PostMapping("/create")
    public Result<StoreOrderDetailVO> create(@RequestBody StoreOrderCreateVO vo) {
        vo.setStoreId(merchantAccessService.resolveStoreId(vo.getStoreId()));
        StoreOrderDetailVO result = storeOrderService.create(vo);
        return Result.OK("下单成功", result);
    }

    /**
     * 门店订单列表（门店视角）
     * 预期权限：门店
     */
    @ApiOperation(value = "门店订单列表")
    @RequiresPermissions("b2b:storeOrder:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bStoreOrder>> list(@RequestParam String storeId,
                                                @RequestParam(required = false) Integer orderStatus,
                                                @RequestParam(defaultValue = "1") Integer pageNo,
                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        storeId = merchantAccessService.resolveStoreId(storeId);
        Page<CmB2bStoreOrder> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStoreOrder> pageList = storeOrderService.listByStore(storeId, orderStatus, page);
        return Result.OK(pageList);
    }

    /**
     * 订单详情
     * 预期权限：门店/管理员
     */
    @ApiOperation(value = "订单详情")
    @RequiresPermissions("b2b:storeOrder:detail")
    @GetMapping("/detail/{id}")
    public Result<StoreOrderDetailVO> detail(@PathVariable String id) {
        StoreOrderDetailVO vo = storeOrderService.detail(id);
        return Result.OK(vo);
    }

    /**
     * 取消订单（仅限待支付状态）
     * 预期权限：门店
     */
    @ApiOperation(value = "取消订单")
    @RequiresPermissions("b2b:storeOrder:cancel")
    @PutMapping("/cancel/{id}")
    public Result<String> cancel(@PathVariable String id,
                                 @RequestParam(required = false) String cancelReason) {
        storeOrderService.cancel(id, cancelReason);
        return Result.OK("取消成功");
    }

    /**
     * 确认收货
     * 预期权限：门店
     */
    @ApiOperation(value = "确认收货")
    @RequiresPermissions("b2b:storeOrder:confirmReceive")
    @PutMapping("/confirm-receive")
    public Result<String> confirmReceive(@RequestBody ConfirmReceiveVO vo) {
        storeOrderService.confirmReceive(vo);
        return Result.OK("收货确认成功");
    }

    /**
     * 管理员订单列表
     * 预期权限：管理员
     */
    @ApiOperation(value = "管理员订单列表")
    @RequiresPermissions("b2b:storeOrder:adminList")
    @GetMapping("/admin/list")
    public Result<IPage<CmB2bStoreOrder>> adminList(CmB2bStoreOrder order,
                                                     @RequestParam(defaultValue = "1") Integer pageNo,
                                                     @RequestParam(defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        QueryWrapper<CmB2bStoreOrder> queryWrapper = QueryGenerator.initQueryWrapper(order, req.getParameterMap());
        queryWrapper.orderByDesc("create_time");
        Page<CmB2bStoreOrder> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bStoreOrder> pageList = storeOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }
}
