package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmLiveOrders;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.service.ICmLiveOrdersService;
import org.jeecg.shop.service.ICmLiveServeProviderService;
import org.jeecg.shop.vo.PlaceOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * @Description: 订单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
@Api(tags="订单信息")
@RestController
@RequestMapping("/shop/cmLiveOrders")
@Slf4j
public class CmLiveOrdersController extends JeecgController<CmLiveOrders, ICmLiveOrdersService> {
	@Autowired
	private ICmLiveOrdersService cmLiveOrdersService;
	@Autowired
	private ICmLiveServeProviderService cmLiveServeProviderService;

	/**
	 * 分页列表查询
	 *
	 * @param cmLiveOrders
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@PermissionData(pageComponent = "business/shop/liveOrders/CmLiveOrdersList")
	@ApiOperation(value="订单信息-分页列表查询", notes="订单信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveOrders>> queryPageList(CmLiveOrders cmLiveOrders,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String userId = "";
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if(sysUser.getRoleCode().contains("supplier")){
			userId = sysUser.getId();
		}
		if(sysUser.getRoleCode().contains("storeUser")){
			LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
					.eq(CmLiveServeProvider::getUserId, sysUser.getId());
			CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(query);
			if (null != liveServeProvider){
				userId = liveServeProvider.getSupplierId();
			}
		}
		Page<CmLiveOrders> page = new Page<CmLiveOrders>(pageNo, pageSize);
		IPage<CmLiveOrders> pageList = cmLiveOrdersService.pageList(page, userId);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmLiveOrders
	 * @return
	 */
	@AutoLog(value = "订单信息-添加")
	@ApiOperation(value="订单信息-添加", notes="订单信息-添加")
	@RequiresPermissions("shop:cm_live_orders:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveOrders cmLiveOrders) {
		cmLiveOrdersService.save(cmLiveOrders);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmLiveOrders
	 * @return
	 */
	@AutoLog(value = "订单信息-编辑")
	@ApiOperation(value="订单信息-编辑", notes="订单信息-编辑")
	@RequiresPermissions("shop:cm_live_orders:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveOrders cmLiveOrders) {
		cmLiveOrdersService.updateById(cmLiveOrders);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单信息-通过id删除")
	@ApiOperation(value="订单信息-通过id删除", notes="订单信息-通过id删除")
	@RequiresPermissions("shop:cm_live_orders:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveOrdersService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "订单信息-批量删除")
	@ApiOperation(value="订单信息-批量删除", notes="订单信息-批量删除")
	@RequiresPermissions("shop:cm_live_orders:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveOrdersService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "订单信息-通过id查询")
	@ApiOperation(value="订单信息-通过id查询", notes="订单信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveOrders> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveOrders cmLiveOrders = cmLiveOrdersService.getById(id);
		if(cmLiveOrders==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveOrders);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveOrders
    */
    @RequiresPermissions("shop:cm_live_orders:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveOrders cmLiveOrders) {
        return super.exportXls(request, cmLiveOrders, CmLiveOrders.class, "订单信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_live_orders:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmLiveOrders.class);
    }

	 /**
	  * 服务下单
	  *
	  * @param placeOrderVo 下单对象
	  * @return
	  */
	 @RequestMapping(value = "/placeOrder", method = RequestMethod.POST)
	 public String placeOrder(@RequestBody PlaceOrderVo placeOrderVo) {
		 return cmLiveOrdersService.placeOrder(placeOrderVo);
	 }
}
