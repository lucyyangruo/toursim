package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopUserCoupon;
import org.jeecg.shop.service.ICmShopUserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import javax.servlet.http.HttpServletRequest;

/**
 * @Description: 用户优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Api(tags="用户优惠券记录表")
@RestController
@RequestMapping("/shop/cmShopUserCoupon")
@Slf4j
public class CmShopUserCouponController extends JeecgController<CmShopUserCoupon, ICmShopUserCouponService> {
	@Autowired
	private ICmShopUserCouponService cmShopUserCouponService;

	@PermissionData(pageComponent = "business/shop/product/CmShopUserCouponList")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopUserCoupon>> queryPageList(CmShopUserCoupon cmShopUserCoupon,
														 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
														 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
														 HttpServletRequest req) {
		QueryWrapper<CmShopUserCoupon> queryWrapper = QueryGenerator.initQueryWrapper(cmShopUserCoupon, req.getParameterMap());
		Page<CmShopUserCoupon> page = new Page<>(pageNo, pageSize);
		IPage<CmShopUserCoupon> pageList = cmShopUserCouponService.queryPageList(page, queryWrapper);
		return Result.OK(pageList);
	}
}
