package org.jeecg.shop.controller;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopOrderRefund;
import org.jeecg.shop.params.CmUserDeliveryParam;
import org.jeecg.shop.service.ICmShopOrderRefundService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.vo.OrderRefundDetail;
import org.jeecg.shop.vo.OrderRefundVo;
import org.jeecg.shop.vo.RefundApprovalParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;

import javax.validation.Valid;


@Api(tags="售后单记录表")
@RestController
@RequestMapping("/shop/cmShopOrderRefund")
@Slf4j
public class CmShopOrderRefundController extends JeecgController<CmShopOrderRefund, ICmShopOrderRefundService> {
	@Autowired
	private ICmShopOrderRefundService cmShopOrderRefundService;

	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "business/shop/order/CmShopOrderRefundList")
	public Result<IPage<OrderRefundVo>> queryPageList(CmShopOrderRefund cmShopOrderRefund, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopOrderRefundService.queryPageList(pageNo,pageSize, cmShopOrderRefund));
	}

	@GetMapping(value = "/cyList")
	@PermissionData(pageComponent = "business/shop/restaurant/CmShopOrderRefundList")
	public Result<IPage<OrderRefundVo>> queryCYPageList(CmShopOrderRefund cmShopOrderRefund, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopOrderRefundService.queryPageList(pageNo,pageSize, cmShopOrderRefund));
	}

	@PostMapping(value = "/apply")
	public Result<String> add(@RequestBody JSONObject jsonObject) {
		Boolean apply = cmShopOrderRefundService.applyOrderRefund(jsonObject);
		if(!apply){
			return Result.error("申请售后失败！");
		}
		return Result.OK("申请售后成功！");
	}

	@GetMapping(value = "/queryOrderRefundStatusType")
	@PermissionData(pageComponent = "business/shop/order/CmShopOrderRefundList")
	public Result queryOrderRefundStatusType(@RequestParam(name = "orderRefundFlag",required = false) String orderRefundFlag){
		return Result.OK(cmShopOrderRefundService.queryOrderRefundStatusType(orderRefundFlag));
	}

	@GetMapping(value = "/queryCYOrderRefundStatusType")
	@PermissionData(pageComponent = "business/shop/restaurant/CmShopOrderRefundList")
	public Result queryCYOrderRefundStatusType(@RequestParam(name = "orderRefundFlag",required = false) String orderRefundFlag){
		return Result.OK(cmShopOrderRefundService.queryOrderRefundStatusType(orderRefundFlag));
	}

	@GetMapping(value = "/queryOrderRefundById")
	public Result queryOrderRefundById(@RequestParam(name="id",required=true) String id) {
		OrderRefundDetail orderRefundDetail = cmShopOrderRefundService.queryOrderRefundById(id);
		if (oConvertUtils.isEmpty(orderRefundDetail)){
			return Result.error("售后信息为空！");
		}
		return Result.OK(orderRefundDetail);
	}

	@PostMapping(value = "/audit")
	public Result audit(@RequestBody RefundApprovalParam approvalParam){
		Boolean audit = cmShopOrderRefundService.audit(approvalParam);
		if(!audit){
			return Result.error("审核提交失败！");
		}
		return Result.OK("审核提交成功！");
	}

	@GetMapping(value = "/delivery")
	public Result delivery(@Valid CmUserDeliveryParam userDeliveryParam){
		Boolean delivery = cmShopOrderRefundService.delivery(userDeliveryParam);
		if(!delivery){
			return Result.error("用户发货失败！");
		}
		return Result.OK("用户发货成功！");
	}

	@PostMapping(value = "/receipt")
	public Result receipt(@RequestBody RefundApprovalParam refundApprovalParam){
		return cmShopOrderRefundService.receipt(refundApprovalParam);
	}
}
