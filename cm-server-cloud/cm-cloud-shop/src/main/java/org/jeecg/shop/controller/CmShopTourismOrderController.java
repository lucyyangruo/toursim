package org.jeecg.shop.controller;

import javax.servlet.http.HttpServletRequest;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopOrder;
import org.jeecg.shop.entity.CmShopTourismOrder;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.service.ICmShopAppService;
import org.jeecg.shop.service.ICmShopTourismOrderService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.vo.OrderPayVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;

import java.util.HashMap;
import java.util.Map;

@Api(tags="旅游产品订单记录")
@RestController
@RequestMapping("/shop/cmShopTourismOrder")
@Slf4j
public class CmShopTourismOrderController extends JeecgController<CmShopTourismOrder, ICmShopTourismOrderService> {
	@Autowired
	private ICmShopTourismOrderService cmShopTourismOrderService;

	

	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "business/shop/tourism/order/CmShopTourismOrderList")
	public Result<IPage<CmShopTourismOrder>> queryPageList(CmShopTourismOrder cmShopTourismOrder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopTourismOrder> queryWrapper = QueryGenerator.initQueryWrapper(cmShopTourismOrder, req.getParameterMap());
		Page<CmShopTourismOrder> page = new Page<CmShopTourismOrder>(pageNo, pageSize);
		IPage<CmShopTourismOrder> pageList = cmShopTourismOrderService.queryPageList(page, queryWrapper);
		return Result.OK(pageList);
	}

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopTourismOrder cmShopTourismOrder) {
		cmShopTourismOrderService.updateById(cmShopTourismOrder);
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopTourismOrderService.removeById(id);
		return Result.OK("删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopTourismOrder> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopTourismOrder cmShopTourismOrder = cmShopTourismOrderService.getById(id);
		if(cmShopTourismOrder==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopTourismOrder);
	}

}
