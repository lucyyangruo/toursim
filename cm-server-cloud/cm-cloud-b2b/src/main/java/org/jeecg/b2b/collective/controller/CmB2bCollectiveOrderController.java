package org.jeecg.b2b.collective.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrder;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveTriggerConfig;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveTriggerConfigMapper;
import org.jeecg.b2b.collective.service.ICmB2bCollectiveOrderService;
import org.jeecg.b2b.collective.service.ICmB2bDeliveryService;
import org.jeecg.b2b.collective.vo.CollectiveDetailVO;
import org.jeecg.b2b.collective.vo.PendingOrderGroupVO;
import org.jeecg.b2b.collective.vo.ShipVO;
import org.jeecg.b2b.collective.vo.SupplierConfirmVO;
import org.jeecg.b2b.collective.vo.TriggerVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "B2B-集采管理")
@RestController
@RequestMapping("/b2b/collective")
@Slf4j
public class CmB2bCollectiveOrderController extends JeecgController<CmB2bCollectiveOrder, ICmB2bCollectiveOrderService> {

    @Autowired
    private ICmB2bCollectiveOrderService collectiveOrderService;

    @Autowired
    private ICmB2bDeliveryService deliveryService;

    @Autowired
    private CmB2bCollectiveTriggerConfigMapper triggerConfigMapper;

    @ApiOperation(value = "获取待集采订单列表")
    @RequiresPermissions("b2b:collective:pendingOrders")
    @GetMapping("/pending-orders")
    public Result<List<PendingOrderGroupVO>> pendingOrders(
            @RequestParam(required = false) String catalogId,
            @RequestParam(required = false) String supplierId) {
        List<PendingOrderGroupVO> list = collectiveOrderService.getPendingOrders(catalogId, supplierId);
        return Result.OK(list);
    }

    @ApiOperation(value = "触发集采")
    @RequiresPermissions("b2b:collective:trigger")
    @PostMapping("/trigger")
    public Result<List<CmB2bCollectiveOrder>> trigger(@RequestBody TriggerVO vo) {
        List<CmB2bCollectiveOrder> result = collectiveOrderService.trigger(vo);
        return Result.OK(result);
    }

    @ApiOperation(value = "集采订单分页列表")
    @RequiresPermissions("b2b:collective:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bCollectiveOrder>> list(
            CmB2bCollectiveOrder order,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        QueryWrapper<CmB2bCollectiveOrder> queryWrapper = QueryGenerator.initQueryWrapper(order, req.getParameterMap());
        Page<CmB2bCollectiveOrder> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bCollectiveOrder> pageList = collectiveOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @ApiOperation(value = "集采订单详情")
    @RequiresPermissions("b2b:collective:detail")
    @GetMapping("/detail/{id}")
    public Result<CollectiveDetailVO> detail(
            @PathVariable String id,
            @RequestParam(required = false, defaultValue = "false") Boolean isAdmin) {
        CollectiveDetailVO detail = collectiveOrderService.detail(id, Boolean.TRUE.equals(isAdmin));
        return Result.OK(detail);
    }

    @ApiOperation(value = "供应商接单确认")
    @RequiresPermissions("b2b:collective:supplierConfirm")
    @PutMapping("/supplier/confirm/{id}")
    public Result<String> supplierConfirm(
            @PathVariable String id,
            @RequestBody SupplierConfirmVO vo) {
        vo.setCollectiveOrderId(id);
        collectiveOrderService.supplierConfirm(vo);
        return Result.OK("接单成功");
    }

    @ApiOperation(value = "发货")
    @RequiresPermissions("b2b:collective:ship")
    @PostMapping("/delivery/ship")
    public Result<String> ship(@RequestBody ShipVO vo) {
        deliveryService.ship(vo);
        return Result.OK("发货成功");
    }

    @ApiOperation(value = "获取集采触发配置列表")
    @RequiresPermissions("b2b:collective:config")
    @GetMapping("/config")
    public Result<List<CmB2bCollectiveTriggerConfig>> getConfig() {
        QueryWrapper<CmB2bCollectiveTriggerConfig> qw = new QueryWrapper<>();
        qw.orderByAsc("id");
        List<CmB2bCollectiveTriggerConfig> list = triggerConfigMapper.selectList(qw);
        return Result.OK(list);
    }

    @ApiOperation(value = "更新集采触发配置")
    @RequiresPermissions("b2b:collective:config")
    @PutMapping("/config")
    public Result<String> updateConfig(@RequestBody CmB2bCollectiveTriggerConfig config) {
        if (config.getId() != null) {
            triggerConfigMapper.updateById(config);
        } else {
            triggerConfigMapper.insert(config);
        }
        return Result.OK("配置已更新");
    }
}
