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
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.params.CmDemandSupplyMaketParam;
import org.jeecg.demand.service.ICmDemandSupplyMarketService;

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
 * @Description: 供应市场
 * @Author: jeecg-boot
 * @Date:   2025-09-10
 * @Version: V1.0
 */
@Api(tags="供应市场")
@RestController
@RequestMapping("/demand/cmDemandSupplyMarket")
@Slf4j
public class CmDemandSupplyMarketController extends JeecgController<CmDemandSupplyMarket, ICmDemandSupplyMarketService> {
	@Autowired
	private ICmDemandSupplyMarketService cmDemandSupplyMarketService;

	/**
	 * 分页列表查询
	 *
	 * @param cmDemandSupplyMarket
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "供应市场-分页列表查询")
	@ApiOperation(value="供应市场-分页列表查询", notes="供应市场-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandSupplyMarket>> queryPageList(CmDemandSupplyMarket cmDemandSupplyMarket,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		return cmDemandSupplyMarketService.selectList(cmDemandSupplyMarket, pageNo, pageSize);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandSupplyMarket
	 * @return
	 */
	@AutoLog(value = "供应市场-添加")
	@ApiOperation(value="供应市场-添加", notes="供应市场-添加")
	@RequiresPermissions("demand:cm_demand_supply_market:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandSupplyMarket cmDemandSupplyMarket) {
		return cmDemandSupplyMarketService.saveSupply(cmDemandSupplyMarket);
		// return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandSupplyMarket
	 * @return
	 */
	@AutoLog(value = "供应市场-编辑")
	@ApiOperation(value="供应市场-编辑", notes="供应市场-编辑")
	@RequiresPermissions("demand:cm_demand_supply_market:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandSupplyMarket cmDemandSupplyMarket) {
		cmDemandSupplyMarketService.updateById(cmDemandSupplyMarket);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "供应市场-通过id删除")
	@ApiOperation(value="供应市场-通过id删除", notes="供应市场-通过id删除")
	@RequiresPermissions("demand:cm_demand_supply_market:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandSupplyMarketService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "供应市场-批量删除")
	@ApiOperation(value="供应市场-批量删除", notes="供应市场-批量删除")
//	@RequiresPermissions("demand:cm_demand_supply_market:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandSupplyMarketService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "供应市场-通过id查询")
	@ApiOperation(value="供应市场-通过id查询", notes="供应市场-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandSupplyMarket> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandSupplyMarket cmDemandSupplyMarket = cmDemandSupplyMarketService.getById(id);
		if(cmDemandSupplyMarket==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandSupplyMarket);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandSupplyMarket
    */
    @RequiresPermissions("demand:cm_demand_supply_market:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandSupplyMarket cmDemandSupplyMarket) {
        return super.exportXls(request, cmDemandSupplyMarket, CmDemandSupplyMarket.class, "供应市场");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_supply_market:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandSupplyMarket.class);
    }

	 /**
	  * 审批
	  */
	 @AutoLog(value = "供应-审批")
	 @ApiOperation(value="供应-审批", notes="供应-审批")
	 @RequestMapping(value = "/approval", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> approval(@RequestBody CmDemandSupplyMarket cmDemandSupplyMarket) {
		 return cmDemandSupplyMarketService.approval(cmDemandSupplyMarket);
	 }

}
