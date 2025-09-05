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
import org.jeecg.shop.entity.CmShopSupplierServiceApply;
import org.jeecg.shop.service.ICmShopSupplierServiceApplyService;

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
 * @Description: cm_shop_supplier_service_apply
 * @Author: jeecg-boot
 * @Date:   2024-08-29
 * @Version: V1.0
 */
@Api(tags="cm_shop_supplier_service_apply")
@RestController
@RequestMapping("/shop/cmShopSupplierServiceApply")
@Slf4j
public class CmShopSupplierServiceApplyController extends JeecgController<CmShopSupplierServiceApply, ICmShopSupplierServiceApplyService> {
	@Autowired
	private ICmShopSupplierServiceApplyService cmShopSupplierServiceApplyService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmShopSupplierServiceApply
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_service_apply-分页列表查询")
	@ApiOperation(value="cm_shop_supplier_service_apply-分页列表查询", notes="cm_shop_supplier_service_apply-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopSupplierServiceApply>> queryPageList(CmShopSupplierServiceApply cmShopSupplierServiceApply,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopSupplierServiceApply> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplierServiceApply, req.getParameterMap());
		Page<CmShopSupplierServiceApply> page = new Page<CmShopSupplierServiceApply>(pageNo, pageSize);
		IPage<CmShopSupplierServiceApply> pageList = cmShopSupplierServiceApplyService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmShopSupplierServiceApply
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_apply-添加")
	@ApiOperation(value="cm_shop_supplier_service_apply-添加", notes="cm_shop_supplier_service_apply-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopSupplierServiceApply cmShopSupplierServiceApply) {
		cmShopSupplierServiceApply.setDelFlag(0);
		cmShopSupplierServiceApplyService.save(cmShopSupplierServiceApply);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmShopSupplierServiceApply
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_apply-编辑")
	@ApiOperation(value="cm_shop_supplier_service_apply-编辑", notes="cm_shop_supplier_service_apply-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopSupplierServiceApply cmShopSupplierServiceApply) {
		cmShopSupplierServiceApplyService.updateById(cmShopSupplierServiceApply);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_apply-通过id删除")
	@ApiOperation(value="cm_shop_supplier_service_apply-通过id删除", notes="cm_shop_supplier_service_apply-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopSupplierServiceApplyService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_apply-批量删除")
	@ApiOperation(value="cm_shop_supplier_service_apply-批量删除", notes="cm_shop_supplier_service_apply-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopSupplierServiceApplyService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_service_apply-通过id查询")
	@ApiOperation(value="cm_shop_supplier_service_apply-通过id查询", notes="cm_shop_supplier_service_apply-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopSupplierServiceApply> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopSupplierServiceApply cmShopSupplierServiceApply = cmShopSupplierServiceApplyService.getById(id);
		if(cmShopSupplierServiceApply==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopSupplierServiceApply);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopSupplierServiceApply
    */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopSupplierServiceApply cmShopSupplierServiceApply) {
        return super.exportXls(request, cmShopSupplierServiceApply, CmShopSupplierServiceApply.class, "cm_shop_supplier_service_apply");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopSupplierServiceApply.class);
    }

}
