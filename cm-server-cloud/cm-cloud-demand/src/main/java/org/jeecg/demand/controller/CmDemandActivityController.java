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
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.service.ICmDemandActivityService;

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
 * @Description: 活动
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="活动")
@RestController
@RequestMapping("/demand/cmDemandActivity")
@Slf4j
public class CmDemandActivityController extends JeecgController<CmDemandActivity, ICmDemandActivityService> {
	@Autowired
	private ICmDemandActivityService cmDemandActivityService;

	/**
	 * 分页列表查询
	 *
	 * @param cmDemandActivity
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "活动-分页列表查询")
	@ApiOperation(value="活动-分页列表查询", notes="活动-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandActivity>> queryPageList(CmDemandActivity cmDemandActivity,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmDemandActivity> queryWrapper = QueryGenerator.initQueryWrapper(cmDemandActivity, req.getParameterMap());
		Page<CmDemandActivity> page = new Page<CmDemandActivity>(pageNo, pageSize);
		IPage<CmDemandActivity> pageList = cmDemandActivityService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandActivity
	 * @return
	 */
	@AutoLog(value = "活动-添加")
	@ApiOperation(value="活动-添加", notes="活动-添加")
	@RequiresPermissions("demand:cm_demand_activity:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandActivity cmDemandActivity) {
		cmDemandActivityService.save(cmDemandActivity);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandActivity
	 * @return
	 */
	@AutoLog(value = "活动-编辑")
	@ApiOperation(value="活动-编辑", notes="活动-编辑")
	@RequiresPermissions("demand:cm_demand_activity:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandActivity cmDemandActivity) {
		cmDemandActivityService.updateById(cmDemandActivity);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "活动-通过id删除")
	@ApiOperation(value="活动-通过id删除", notes="活动-通过id删除")
	@RequiresPermissions("demand:cm_demand_activity:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandActivityService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "活动-批量删除")
	@ApiOperation(value="活动-批量删除", notes="活动-批量删除")
	@RequiresPermissions("demand:cm_demand_activity:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandActivityService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "活动-通过id查询")
	@ApiOperation(value="活动-通过id查询", notes="活动-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandActivity> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandActivity cmDemandActivity = cmDemandActivityService.getById(id);
		if(cmDemandActivity==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandActivity);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandActivity
    */
    @RequiresPermissions("demand:cm_demand_activity:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandActivity cmDemandActivity) {
        return super.exportXls(request, cmDemandActivity, CmDemandActivity.class, "活动");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_activity:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandActivity.class);
    }

}
