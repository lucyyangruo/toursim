package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopGroupOrder;
import org.jeecg.shop.params.CmShopGroupOrderParam;
import org.jeecg.shop.service.ICmShopGroupOrderService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.vo.CmShopGroupOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: cm_shop_group_order
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
@Api(tags="cm_shop_group_order")
@RestController
@RequestMapping("/shop/cmShopGroupOrder")
@Slf4j
public class CmShopGroupOrderController extends JeecgController<CmShopGroupOrder, ICmShopGroupOrderService> {
	@Autowired
	private ICmShopGroupOrderService cmShopGroupOrderService;

	/**
	 * 分页列表查询
	 *
	 * @param cmShopGroupOrder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_shop_group_order-分页列表查询")
	@ApiOperation(value="cm_shop_group_order-分页列表查询", notes="cm_shop_group_order-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopGroupOrderVo>> queryPageList(CmShopGroupOrderParam cmShopGroupOrder,
														   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
														   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
														   HttpServletRequest req) {
		Page<CmShopGroupOrder> page = new Page<CmShopGroupOrder>(pageNo, pageSize);
		IPage<CmShopGroupOrderVo> pageList = cmShopGroupOrderService.queryPageList(page, cmShopGroupOrder);
		return Result.OK(pageList);
	}

	 /**
	  * 详情
	  */
	 @ApiOperation(value="订单详情", notes="订单详情")
	 @GetMapping(value = "/detail")
	 public Result<?> queryPageList(CmShopGroupOrder cmShopGroupOrder) {
		 return Result.OK(cmShopGroupOrderService.getDetail(cmShopGroupOrder));
	 }

	/**
	 *   添加
	 *
	 * @param cmShopGroupOrder
	 * @return
	 */
	@AutoLog(value = "cm_shop_group_order-添加")
	@ApiOperation(value="cm_shop_group_order-添加", notes="cm_shop_group_order-添加")
	@RequiresPermissions("shop:cm_shop_group_order:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopGroupOrder cmShopGroupOrder) {
		cmShopGroupOrderService.save(cmShopGroupOrder);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmShopGroupOrder
	 * @return
	 */
	@AutoLog(value = "cm_shop_group_order-编辑")
	@ApiOperation(value="cm_shop_group_order-编辑", notes="cm_shop_group_order-编辑")
	@RequiresPermissions("shop:cm_shop_group_order:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopGroupOrder cmShopGroupOrder) {
		cmShopGroupOrderService.updateById(cmShopGroupOrder);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_group_order-通过id删除")
	@ApiOperation(value="cm_shop_group_order-通过id删除", notes="cm_shop_group_order-通过id删除")
	@RequiresPermissions("shop:cm_shop_group_order:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopGroupOrderService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_group_order-批量删除")
	@ApiOperation(value="cm_shop_group_order-批量删除", notes="cm_shop_group_order-批量删除")
	@RequiresPermissions("shop:cm_shop_group_order:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopGroupOrderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_group_order-通过id查询")
	@ApiOperation(value="cm_shop_group_order-通过id查询", notes="cm_shop_group_order-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopGroupOrder> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopGroupOrder cmShopGroupOrder = cmShopGroupOrderService.getById(id);
		if(cmShopGroupOrder==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopGroupOrder);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopGroupOrder
    */
    @RequiresPermissions("shop:cm_shop_group_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopGroupOrder cmShopGroupOrder) {
        return super.exportXls(request, cmShopGroupOrder, CmShopGroupOrder.class, "cm_shop_group_order");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_group_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopGroupOrder.class);
    }

}
