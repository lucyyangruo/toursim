package org.jeecg.shop.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopOrder;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.service.ICmShopAppService;
import org.jeecg.shop.service.ICmShopOrderService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.vo.OrderPayVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 订单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-09
 * @Version: V1.0
 */
@Api(tags="订单记录表")
@RestController
@RequestMapping("/shop/cmShopOrder")
@Slf4j
public class CmShopOrderController extends JeecgController<CmShopOrder, ICmShopOrderService> {

	@Autowired
	private ICmShopOrderService cmShopOrderService;
	@Autowired
	private ICmShopAppService cmShopAppService;
	@Autowired
	private ICmShopUserService cmShopUserService;


	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "business/shop/order/CmShopOrderList")
	public Result<IPage<CmShopOrder>> queryPageList(CmShopOrder cmShopOrder, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopOrderService.queryPageList(pageNo, pageSize,cmShopOrder));
	}

	@GetMapping(value = "/cyList")
	@PermissionData(pageComponent = "business/shop/restaurant/CmShopOrderList")
	public Result<IPage<CmShopOrder>> queryCYPageList(CmShopOrder cmShopOrder, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopOrderService.queryPageList(pageNo, pageSize,cmShopOrder));
	}

	 @RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> edit(@RequestBody CmShopOrder cmShopOrder) {
		 cmShopOrderService.updateById(cmShopOrder);
		 return Result.OK("编辑成功!");
	 }

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopOrder cmShopOrder) {
        return super.exportXls(request, cmShopOrder, CmShopOrder.class, "订单记录表");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopOrder.class);
    }

	@PermissionData(pageComponent = "business/shop/order/CmShopOrderList")
	@GetMapping(value = "/queryOrderStatusType")
	public Result queryOrderStatusType(@RequestParam(name = "orderFlag",required = false) String orderFlag){
		return Result.OK(cmShopOrderService.queryOrderStatusType(orderFlag));
	}

	@PermissionData(pageComponent = "business/shop/restaurant/CmShopOrderList")
	@GetMapping(value = "/queryCYOrderStatusType")
	public Result queryCYOrderStatusType(@RequestParam(name = "orderFlag",required = false) String orderFlag){
		return Result.OK(cmShopOrderService.queryOrderStatusType(orderFlag));
	}

	@GetMapping(value = "/delivery")
	public Result delivery(@RequestParam Map<String,Object> paramMap){
		Boolean delivery = cmShopOrderService.delivery(paramMap);
		if (!delivery) {
			return Result.error("发货失败!");
		}
		return Result.OK("发货成功!");
	}

	@GetMapping(value="/cancelApplyAudit")
	public Result confirmCancel(@RequestParam Map<String,Object> paramMap){
		Boolean confirmCancel = cmShopOrderService.cancelApplyAudit(paramMap);
		if (!confirmCancel){
			return Result.error("审核失败!");
		}
		return Result.OK("审核成功");
	}

	@GetMapping(value="/receipt")
    public Result confirmReceipt(@RequestParam(name = "orderId",required = true) String orderId){
		Boolean receipt = cmShopOrderService.receipt(orderId);
		if (!receipt){
			return Result.error("收货失败!");
		}
		return Result.OK("收货成功");
	}

	@GetMapping(value="/evaluate")
	public Result evaluate(@RequestParam Map<String,Object> paramMap){
		Boolean evaluate = cmShopOrderService.evaluate(paramMap);
		if (!evaluate){
			return Result.error("评价失败!");
		}
		return Result.OK("评价成功");
	}

	@GetMapping(value = "/scheduled")
	public void scheduled(@RequestParam String... parameter) {
		cmShopOrderService.scheduled(parameter);
	}

	@GetMapping(value = "/close")
	public void close() {
		cmShopOrderService.close();
	}
}


