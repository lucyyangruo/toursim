package org.jeecg.inventory.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.entity.CmInventorySalesOrder;
import org.jeecg.inventory.entity.CmInventorySalesOrderItem;
import org.jeecg.inventory.service.ICmInventorySalesOrderItemService;
import org.jeecg.inventory.service.ICmInventorySalesOrderService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 销售订单
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Api(tags="销售订单")
@RestController
@RequestMapping("/inventory/cmInventorySalesOrder")
@Slf4j
public class CmInventorySalesOrderController extends JeecgController<CmInventorySalesOrder, ICmInventorySalesOrderService> {
	@Autowired
	private ICmInventorySalesOrderService cmInventorySalesOrderService;

	@Autowired
	private ICmInventorySalesOrderItemService cmInventorySalesOrderItemService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmInventorySalesOrder
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "销售订单-分页列表查询")
	@ApiOperation(value="销售订单-分页列表查询", notes="销售订单-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmInventorySalesOrder>> queryPageList(CmInventorySalesOrder cmInventorySalesOrder,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmInventorySalesOrder> queryWrapper = QueryGenerator.initQueryWrapper(cmInventorySalesOrder, req.getParameterMap());
		Page<CmInventorySalesOrder> page = new Page<CmInventorySalesOrder>(pageNo, pageSize);
		IPage<CmInventorySalesOrder> pageList = cmInventorySalesOrderService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmInventorySalesOrder
	 * @return
	 */
	@AutoLog(value = "销售订单-添加")
	@ApiOperation(value="销售订单-添加", notes="销售订单-添加")
	@RequiresPermissions("inventory:cm_inventory_sales_order:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventorySalesOrder cmInventorySalesOrder) {
		cmInventorySalesOrderService.add(cmInventorySalesOrder);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmInventorySalesOrder
	 * @return
	 */
	@AutoLog(value = "销售订单-编辑")
	@ApiOperation(value="销售订单-编辑", notes="销售订单-编辑")
	@RequiresPermissions("inventory:cm_inventory_sales_order:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventorySalesOrder cmInventorySalesOrder) {
		cmInventorySalesOrderService.updateById(cmInventorySalesOrder);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "销售订单-通过id删除")
	@ApiOperation(value="销售订单-通过id删除", notes="销售订单-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_sales_order:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventorySalesOrderService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "销售订单-批量删除")
	@ApiOperation(value="销售订单-批量删除", notes="销售订单-批量删除")
	@RequiresPermissions("inventory:cm_inventory_sales_order:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventorySalesOrderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "销售订单-通过id查询")
	@ApiOperation(value="销售订单-通过id查询", notes="销售订单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventorySalesOrder> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventorySalesOrder cmInventorySalesOrder = cmInventorySalesOrderService.getById(id);
		List<CmInventorySalesOrderItem> list = cmInventorySalesOrderItemService.list(new QueryWrapper<CmInventorySalesOrderItem>().lambda().eq(CmInventorySalesOrderItem::getOrderId, id));
		cmInventorySalesOrder.setItems(list);
		if(cmInventorySalesOrder==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventorySalesOrder);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventorySalesOrder
    */
    @RequiresPermissions("inventory:cm_inventory_sales_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventorySalesOrder cmInventorySalesOrder) {
        return super.exportXls(request, cmInventorySalesOrder, CmInventorySalesOrder.class, "销售订单");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_sales_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventorySalesOrder.class);
    }

}
