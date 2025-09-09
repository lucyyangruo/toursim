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
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.service.ICmDemandDemandService;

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
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="需求")
@RestController
@RequestMapping("/demand/cmDemandDemand")
@Slf4j
public class CmDemandDemandController extends JeecgController<CmDemandDemand, ICmDemandDemandService> {
	@Autowired
	private ICmDemandDemandService cmDemandDemandService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmDemandDemand
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "需求-分页列表查询")
	@ApiOperation(value="需求-分页列表查询", notes="需求-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandDemand>> queryPageList(CmDemandDemand cmDemandDemand,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmDemandDemand> queryWrapper = QueryGenerator.initQueryWrapper(cmDemandDemand, req.getParameterMap());
		Page<CmDemandDemand> page = new Page<CmDemandDemand>(pageNo, pageSize);
		IPage<CmDemandDemand> pageList = cmDemandDemandService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmDemandDemand
	 * @return
	 */
	@AutoLog(value = "需求-添加")
	@ApiOperation(value="需求-添加", notes="需求-添加")
	@RequiresPermissions("demand:cm_demand_demand:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandDemand cmDemandDemand) {
		cmDemandDemandService.save(cmDemandDemand);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmDemandDemand
	 * @return
	 */
	@AutoLog(value = "需求-编辑")
	@ApiOperation(value="需求-编辑", notes="需求-编辑")
	@RequiresPermissions("demand:cm_demand_demand:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandDemand cmDemandDemand) {
		cmDemandDemandService.updateById(cmDemandDemand);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "需求-通过id删除")
	@ApiOperation(value="需求-通过id删除", notes="需求-通过id删除")
	@RequiresPermissions("demand:cm_demand_demand:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandDemandService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "需求-批量删除")
	@ApiOperation(value="需求-批量删除", notes="需求-批量删除")
	@RequiresPermissions("demand:cm_demand_demand:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandDemandService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "需求-通过id查询")
	@ApiOperation(value="需求-通过id查询", notes="需求-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandDemand> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandDemand cmDemandDemand = cmDemandDemandService.getById(id);
		if(cmDemandDemand==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandDemand);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandDemand
    */
    @RequiresPermissions("demand:cm_demand_demand:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandDemand cmDemandDemand) {
        return super.exportXls(request, cmDemandDemand, CmDemandDemand.class, "需求");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_demand:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandDemand.class);
    }

}
