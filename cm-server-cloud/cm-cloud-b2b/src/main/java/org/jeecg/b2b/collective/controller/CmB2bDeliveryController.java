package org.jeecg.b2b.collective.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.common.service.B2bDisplayNameService;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.service.ICmB2bDeliveryService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Api(tags = "B2B-发货管理")
@RestController
@RequestMapping("/b2b/delivery")
@Slf4j
public class CmB2bDeliveryController extends JeecgController<CmB2bDelivery, ICmB2bDeliveryService> {

    @Autowired
    private ICmB2bDeliveryService deliveryService;

    @Autowired
    private B2bDisplayNameService displayNameService;

    @ApiOperation(value = "发货记录分页列表")
    @RequiresPermissions("b2b:delivery:list")
    @GetMapping("/list")
    public Result<IPage<CmB2bDelivery>> list(
            @RequestParam(required = false) String collectiveOrderId,
            @RequestParam(required = false) String storeId,
            @RequestParam(required = false) String supplierId,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        CmB2bDelivery entity = new CmB2bDelivery();
        QueryWrapper<CmB2bDelivery> queryWrapper = QueryGenerator.initQueryWrapper(entity, req.getParameterMap());
        Page<CmB2bDelivery> page = new Page<>(pageNo, pageSize);
        IPage<CmB2bDelivery> pageList = deliveryService.page(page, queryWrapper);
        displayNameService.enrichDeliveries(pageList.getRecords());
        return Result.OK(pageList);
    }

    @ApiOperation(value = "发货详情")
    @RequiresPermissions("b2b:delivery:detail")
    @GetMapping("/detail/{id}")
    public Result<CmB2bDelivery> detail(@PathVariable String id) {
        CmB2bDelivery delivery = deliveryService.detail(id);
        if (delivery != null) {
            displayNameService.enrichDeliveries(java.util.Collections.singletonList(delivery));
        }
        return Result.OK(delivery);
    }

    @ApiOperation(value = "标记发货异常")
    @RequiresPermissions("b2b:delivery:exception")
    @PutMapping("/exception/{id}")
    public Result<String> markException(
            @PathVariable String id,
            @RequestParam(required = false) String remark) {
        deliveryService.markException(id, remark);
        return Result.OK("已标记异常");
    }
}
