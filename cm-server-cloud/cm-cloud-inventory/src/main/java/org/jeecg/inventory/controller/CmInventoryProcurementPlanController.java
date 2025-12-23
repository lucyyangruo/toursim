package org.jeecg.inventory.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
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
import org.jeecg.inventory.annotation.DataIsolation;
import org.jeecg.inventory.entity.CmInventoryProcurementPlan;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanService;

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
 * @Description: cm_inventory_procurement_plan
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
@Api(tags="cm_inventory_procurement_plan")
@RestController
@RequestMapping("/inventory/cmInventoryProcurementPlan")
@Slf4j
public class CmInventoryProcurementPlanController extends JeecgController<CmInventoryProcurementPlan, ICmInventoryProcurementPlanService> {
	@Autowired
	private ICmInventoryProcurementPlanService cmInventoryProcurementPlanService;

	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryProcurementPlan
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_procurement_plan-分页列表查询")
	@ApiOperation(value="cm_inventory_procurement_plan-分页列表查询", notes="cm_inventory_procurement_plan-分页列表查询")
	@GetMapping(value = "/list")
	@DataIsolation
	public Result<IPage<CmInventoryProcurementPlan>> queryPageList(CmInventoryProcurementPlan cmInventoryProcurementPlan,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmInventoryProcurementPlan> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryProcurementPlan, req.getParameterMap());
		Page<CmInventoryProcurementPlan> page = new Page<>(pageNo, pageSize);
		IPage<CmInventoryProcurementPlan> pageList = cmInventoryProcurementPlanService.getPage(page, cmInventoryProcurementPlan);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmInventoryProcurementPlan
	 * @return
	 */
	@AutoLog(value = "cm_inventory_procurement_plan-添加")
	@ApiOperation(value="cm_inventory_procurement_plan-添加", notes="cm_inventory_procurement_plan-添加")
	@RequiresPermissions("inventory:cm_inventory_procurement_plan:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryProcurementPlan cmInventoryProcurementPlan) {
		return cmInventoryProcurementPlanService.add(cmInventoryProcurementPlan);
	}

	/**
	 *  编辑
	 *
	 * @param cmInventoryProcurementPlan
	 * @return
	 */
	@AutoLog(value = "cm_inventory_procurement_plan-编辑")
	@ApiOperation(value="cm_inventory_procurement_plan-编辑", notes="cm_inventory_procurement_plan-编辑")
	@RequiresPermissions("inventory:cm_inventory_procurement_plan:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryProcurementPlan cmInventoryProcurementPlan) {
		// cmInventoryProcurementPlanService.updateById(cmInventoryProcurementPlan);
		return cmInventoryProcurementPlanService.update(cmInventoryProcurementPlan);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_inventory_procurement_plan-通过id删除")
	@ApiOperation(value="cm_inventory_procurement_plan-通过id删除", notes="cm_inventory_procurement_plan-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_procurement_plan:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryProcurementPlanService.delete(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_inventory_procurement_plan-批量删除")
	@ApiOperation(value="cm_inventory_procurement_plan-批量删除", notes="cm_inventory_procurement_plan-批量删除")
	@RequiresPermissions("inventory:cm_inventory_procurement_plan:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryProcurementPlanService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_procurement_plan-通过id查询")
	@ApiOperation(value="cm_inventory_procurement_plan-通过id查询", notes="cm_inventory_procurement_plan-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryProcurementPlan> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryProcurementPlan cmInventoryProcurementPlan = cmInventoryProcurementPlanService.getById(id);
		if(cmInventoryProcurementPlan==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryProcurementPlan);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryProcurementPlan
    */
    @RequiresPermissions("inventory:cm_inventory_procurement_plan:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryProcurementPlan cmInventoryProcurementPlan) {
        return super.exportXls(request, cmInventoryProcurementPlan, CmInventoryProcurementPlan.class, "cm_inventory_procurement_plan");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_procurement_plan:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventoryProcurementPlan.class);
    }

	@GetMapping("/queryList")
	public Result<?> queryList(){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String today = sdf.format(new Date());
		List<CmInventoryProcurementPlan> list = cmInventoryProcurementPlanService.list(new QueryWrapper<CmInventoryProcurementPlan>().lambda().gt(CmInventoryProcurementPlan::getPlanDate,today));
		return Result.ok(list);
	}

}
