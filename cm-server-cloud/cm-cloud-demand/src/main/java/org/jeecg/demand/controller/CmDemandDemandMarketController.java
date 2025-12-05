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
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.service.ICmDemandDemandMarketService;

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
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
@Api(tags="cm_demand_demand_market")
@RestController
@RequestMapping("/demand/cmDemandDemandMarket")
@Slf4j
public class CmDemandDemandMarketController extends JeecgController<CmDemandDemandMarket, ICmDemandDemandMarketService> {
	@Autowired
	private ICmDemandDemandMarketService cmDemandDemandMarketService;

	/**
	 * 分页列表查询
	 *
	 * @param cmDemandDemandMarket
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_demand_demand_market-分页列表查询")
	@ApiOperation(value="cm_demand_demand_market-分页列表查询", notes="cm_demand_demand_market-分页列表查询")
	@GetMapping(value = "/list")
	@IgnoreAuth
	public Result<IPage<CmDemandDemandMarket>> queryPageList(CmDemandDemandMarket cmDemandDemandMarket,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmDemandDemandMarket> queryWrapper = QueryGenerator.initQueryWrapper(cmDemandDemandMarket, req.getParameterMap());
		// queryWrapper.lambda().orderByDesc(CmDemandDemandMarket::getCreateTime);
		Page<CmDemandDemandMarket> page = new Page<>(pageNo, pageSize);
		IPage<CmDemandDemandMarket> pageList = cmDemandDemandMarketService.getPage(page, cmDemandDemandMarket);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandDemandMarket
	 * @return
	 */
	@AutoLog(value = "cm_demand_demand_market-添加")
	@ApiOperation(value="cm_demand_demand_market-添加", notes="cm_demand_demand_market-添加")
	@RequiresPermissions("demand:cm_demand_demand_market:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandDemandMarket cmDemandDemandMarket) {
		cmDemandDemandMarket.setDemandState("1");
		cmDemandDemandMarket.setDelFlag(CommonConstant.DEL_FLAG_0);
		cmDemandDemandMarketService.save(cmDemandDemandMarket);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandDemandMarket
	 * @return
	 */
	@AutoLog(value = "cm_demand_demand_market-编辑")
	@ApiOperation(value="cm_demand_demand_market-编辑", notes="cm_demand_demand_market-编辑")
	@RequiresPermissions("demand:cm_demand_demand_market:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandDemandMarket cmDemandDemandMarket) {
		cmDemandDemandMarketService.updateById(cmDemandDemandMarket);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_demand_demand_market-通过id删除")
	@ApiOperation(value="cm_demand_demand_market-通过id删除", notes="cm_demand_demand_market-通过id删除")
	@RequiresPermissions("demand:cm_demand_demand_market:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandDemandMarketService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_demand_demand_market-批量删除")
	@ApiOperation(value="cm_demand_demand_market-批量删除", notes="cm_demand_demand_market-批量删除")
//	@RequiresPermissions("demand:cm_demand_demand_market:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandDemandMarketService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_demand_demand_market-通过id查询")
	@ApiOperation(value="cm_demand_demand_market-通过id查询", notes="cm_demand_demand_market-通过id查询")
	@GetMapping(value = "/queryById")
	@IgnoreAuth
	public Result<CmDemandDemandMarket> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandDemandMarket cmDemandDemandMarket = cmDemandDemandMarketService.getById(id);
		if(cmDemandDemandMarket==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandDemandMarket);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandDemandMarket
    */
    @RequiresPermissions("demand:cm_demand_demand_market:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandDemandMarket cmDemandDemandMarket) {
        return super.exportXls(request, cmDemandDemandMarket, CmDemandDemandMarket.class, "cm_demand_demand_market");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_demand_market:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandDemandMarket.class);
    }

	 /**
	  * 审批
	  */
	 @AutoLog(value = "需求-审批")
	 @ApiOperation(value="需求-审批", notes="需求-审批")
	 @RequestMapping(value = "/approval", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> approval(@RequestBody CmDemandDemandMarket cmDemandDemandMarket) {
		 return cmDemandDemandMarketService.approval(cmDemandDemandMarket);
	 }
}
