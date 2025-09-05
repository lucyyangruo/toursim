package org.jeecg.shop.controller;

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
import org.jeecg.shop.entity.CmShopOrderTourismProduct;
import org.jeecg.shop.service.ICmShopOrderTourismProductService;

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
 * @Description: 订单l旅游产品记录表
 * @Author: jeecg-boot
 * @Date:   2024-12-09
 * @Version: V1.0
 */
@Api(tags="订单l旅游产品记录表")
@RestController
@RequestMapping("/shop/cmShopOrderTourismProduct")
@Slf4j
public class CmShopOrderTourismProductController extends JeecgController<CmShopOrderTourismProduct, ICmShopOrderTourismProductService> {
	@Autowired
	private ICmShopOrderTourismProductService cmShopOrderTourismProductService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmShopOrderTourismProduct
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "订单l旅游产品记录表-分页列表查询")
	@ApiOperation(value="订单l旅游产品记录表-分页列表查询", notes="订单l旅游产品记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopOrderTourismProduct>> queryPageList(CmShopOrderTourismProduct cmShopOrderTourismProduct,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopOrderTourismProduct> queryWrapper = QueryGenerator.initQueryWrapper(cmShopOrderTourismProduct, req.getParameterMap());
		Page<CmShopOrderTourismProduct> page = new Page<CmShopOrderTourismProduct>(pageNo, pageSize);
		IPage<CmShopOrderTourismProduct> pageList = cmShopOrderTourismProductService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmShopOrderTourismProduct
	 * @return
	 */
	@AutoLog(value = "订单l旅游产品记录表-添加")
	@ApiOperation(value="订单l旅游产品记录表-添加", notes="订单l旅游产品记录表-添加")
	@RequiresPermissions("shop:cm_shop_order_tourism_product:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopOrderTourismProduct cmShopOrderTourismProduct) {
		cmShopOrderTourismProductService.save(cmShopOrderTourismProduct);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmShopOrderTourismProduct
	 * @return
	 */
	@AutoLog(value = "订单l旅游产品记录表-编辑")
	@ApiOperation(value="订单l旅游产品记录表-编辑", notes="订单l旅游产品记录表-编辑")
	@RequiresPermissions("shop:cm_shop_order_tourism_product:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopOrderTourismProduct cmShopOrderTourismProduct) {
		cmShopOrderTourismProductService.updateById(cmShopOrderTourismProduct);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "订单l旅游产品记录表-通过id删除")
	@ApiOperation(value="订单l旅游产品记录表-通过id删除", notes="订单l旅游产品记录表-通过id删除")
	@RequiresPermissions("shop:cm_shop_order_tourism_product:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopOrderTourismProductService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "订单l旅游产品记录表-批量删除")
	@ApiOperation(value="订单l旅游产品记录表-批量删除", notes="订单l旅游产品记录表-批量删除")
	@RequiresPermissions("shop:cm_shop_order_tourism_product:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopOrderTourismProductService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "订单l旅游产品记录表-通过id查询")
	@ApiOperation(value="订单l旅游产品记录表-通过id查询", notes="订单l旅游产品记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopOrderTourismProduct> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopOrderTourismProduct cmShopOrderTourismProduct = cmShopOrderTourismProductService.getById(id);
		if(cmShopOrderTourismProduct==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopOrderTourismProduct);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopOrderTourismProduct
    */
    @RequiresPermissions("shop:cm_shop_order_tourism_product:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopOrderTourismProduct cmShopOrderTourismProduct) {
        return super.exportXls(request, cmShopOrderTourismProduct, CmShopOrderTourismProduct.class, "订单l旅游产品记录表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_order_tourism_product:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopOrderTourismProduct.class);
    }

}
