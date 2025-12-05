package org.jeecg.demand.controller;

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
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.service.ICmDemandSupplierService;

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
 * @Description: 供应
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="供应")
@RestController
@RequestMapping("/demand/cmDemandSupplier")
@Slf4j
public class CmDemandSupplierController extends JeecgController<CmDemandSupplier, ICmDemandSupplierService> {
	@Autowired
	private ICmDemandSupplierService cmDemandSupplierService;

	/**
	 * 分页列表查询 你tm还调试吗
	 *
	 * @param cmDemandSupplier
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "供应-分页列表查询")
	@ApiOperation(value="供应-分页列表查询", notes="供应-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandSupplier>> queryPageList(CmDemandSupplier cmDemandSupplier,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		return cmDemandSupplierService.selectList(cmDemandSupplier, pageNo, pageSize);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandSupplier
	 * @return
	 */
	@AutoLog(value = "供应-添加")
	@ApiOperation(value="供应-添加", notes="供应-添加")
	@RequiresPermissions("demand:cm_demand_supplier:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandSupplier cmDemandSupplier) {
		cmDemandSupplier.setDelFlag(0);
		cmDemandSupplierService.save(cmDemandSupplier);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandSupplier
	 * @return
	 */
	@AutoLog(value = "供应-编辑")
	@ApiOperation(value="供应-编辑", notes="供应-编辑")
	// @RequiresPermissions("demand:cm_demand_supplier:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandSupplier cmDemandSupplier) {
		return cmDemandSupplierService.updateSupplier(cmDemandSupplier);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应-通过id删除")
	@ApiOperation(value="供应-通过id删除", notes="供应-通过id删除")
	@RequiresPermissions("demand:cm_demand_supplier:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandSupplierService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "供应-批量删除")
	@ApiOperation(value="供应-批量删除", notes="供应-批量删除")
	@RequiresPermissions("demand:cm_demand_supplier:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandSupplierService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "供应-通过id查询")
	@ApiOperation(value="供应-通过id查询", notes="供应-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandSupplier> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandSupplier cmDemandSupplier = cmDemandSupplierService.getById(id);
		if(cmDemandSupplier==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandSupplier);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandSupplier
    */
    @RequiresPermissions("demand:cm_demand_supplier:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandSupplier cmDemandSupplier) {
        return super.exportXls(request, cmDemandSupplier, CmDemandSupplier.class, "供应");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_supplier:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandSupplier.class);
    }

	 /**
	  * 合同-供应列表
	  */
	 /*@ApiOperation(value="合同-供应列表", notes="合同-供应列表")
	 @GetMapping(value = "/querySupplierList")
	 public Result<CmDemandSupplier> querySupplierList(@RequestParam("demandId") String demandId) {
		 return cmDemandSupplierService.querySupplierList(demandId);
	 }*/

	 /**
	  * 确认中选列表
	  */
	 @GetMapping("/selectedList")
	 public Result<IPage<CmDemandSupplier>> selectedList(
			 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
			 @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
			 CmDemandSupplier cmDemandSupplier
	 ) {
		 return cmDemandSupplierService.selectedList(cmDemandSupplier, pageNo, pageSize);
	 }

}
