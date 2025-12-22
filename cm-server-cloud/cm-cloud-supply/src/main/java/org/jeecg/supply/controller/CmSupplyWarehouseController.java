package org.jeecg.supply.controller;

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
import org.jeecg.supply.entity.CmSupplyWarehouse;
import org.jeecg.supply.service.ICmSupplyWarehouseService;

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
 * @Description: 仓库信息
 * @Author: jeecg-boot
 * @Date:   2025-12-05
 * @Version: V1.0
 */
@Api(tags="仓库信息")
@RestController
@RequestMapping("/supply/cmSupplyWarehouse")
@Slf4j
public class CmSupplyWarehouseController extends JeecgController<CmSupplyWarehouse, ICmSupplyWarehouseService> {
	@Autowired
	private ICmSupplyWarehouseService cmSupplyWarehouseService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmSupplyWarehouse
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "仓库信息-分页列表查询")
	@ApiOperation(value="仓库信息-分页列表查询", notes="仓库信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmSupplyWarehouse>> queryPageList(CmSupplyWarehouse cmSupplyWarehouse,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmSupplyWarehouse> queryWrapper = QueryGenerator.initQueryWrapper(cmSupplyWarehouse, req.getParameterMap());
		Page<CmSupplyWarehouse> page = new Page<CmSupplyWarehouse>(pageNo, pageSize);
		IPage<CmSupplyWarehouse> pageList = cmSupplyWarehouseService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmSupplyWarehouse
	 * @return
	 */
	@AutoLog(value = "仓库信息-添加")
	@ApiOperation(value="仓库信息-添加", notes="仓库信息-添加")
	@RequiresPermissions("supply:cm_supply_warehouse:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmSupplyWarehouse cmSupplyWarehouse) {
		cmSupplyWarehouseService.save(cmSupplyWarehouse);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmSupplyWarehouse
	 * @return
	 */
	@AutoLog(value = "仓库信息-编辑")
	@ApiOperation(value="仓库信息-编辑", notes="仓库信息-编辑")
	@RequiresPermissions("supply:cm_supply_warehouse:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmSupplyWarehouse cmSupplyWarehouse) {
		cmSupplyWarehouseService.updateById(cmSupplyWarehouse);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "仓库信息-通过id删除")
	@ApiOperation(value="仓库信息-通过id删除", notes="仓库信息-通过id删除")
	@RequiresPermissions("supply:cm_supply_warehouse:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmSupplyWarehouseService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "仓库信息-批量删除")
	@ApiOperation(value="仓库信息-批量删除", notes="仓库信息-批量删除")
	@RequiresPermissions("supply:cm_supply_warehouse:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmSupplyWarehouseService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "仓库信息-通过id查询")
	@ApiOperation(value="仓库信息-通过id查询", notes="仓库信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmSupplyWarehouse> queryById(@RequestParam(name="id",required=true) String id) {
		CmSupplyWarehouse cmSupplyWarehouse = cmSupplyWarehouseService.getById(id);
		if(cmSupplyWarehouse==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmSupplyWarehouse);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmSupplyWarehouse
    */
    @RequiresPermissions("supply:cm_supply_warehouse:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmSupplyWarehouse cmSupplyWarehouse) {
        return super.exportXls(request, cmSupplyWarehouse, CmSupplyWarehouse.class, "仓库信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("supply:cm_supply_warehouse:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmSupplyWarehouse.class);
    }

	 @GetMapping("/getWarehouseList")
	 public Result<?> getWarehouseList(){
		 return Result.OK(cmSupplyWarehouseService.list());
	 }

}
