package org.jeecg.supply.controller;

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
import org.jeecg.supply.entity.CmSupplySupplier;
import org.jeecg.supply.service.ICmSupplySupplierService;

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
 * @Description: cm_supply_supplier
 * @Author: jeecg-boot
 * @Date:   2025-11-24
 * @Version: V1.0
 */
@Api(tags="cm_supply_supplier")
@RestController
@RequestMapping("/supply/cmSupplySupplier")
@Slf4j
public class CmSupplySupplierController extends JeecgController<CmSupplySupplier, ICmSupplySupplierService> {
	@Autowired
	private ICmSupplySupplierService cmSupplySupplierService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmSupplySupplier
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_supply_supplier-分页列表查询")
	@ApiOperation(value="cm_supply_supplier-分页列表查询", notes="cm_supply_supplier-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmSupplySupplier>> queryPageList(CmSupplySupplier cmSupplySupplier,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmSupplySupplier> queryWrapper = QueryGenerator.initQueryWrapper(cmSupplySupplier, req.getParameterMap());
		Page<CmSupplySupplier> page = new Page<CmSupplySupplier>(pageNo, pageSize);
		IPage<CmSupplySupplier> pageList = cmSupplySupplierService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmSupplySupplier
	 * @return
	 */
	@AutoLog(value = "cm_supply_supplier-添加")
	@ApiOperation(value="cm_supply_supplier-添加", notes="cm_supply_supplier-添加")
	@RequiresPermissions("supply:cm_supply_supplier:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmSupplySupplier cmSupplySupplier) {
		cmSupplySupplier.setApplicationTime(new Date());
		cmSupplySupplierService.save(cmSupplySupplier);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmSupplySupplier
	 * @return
	 */
	@AutoLog(value = "cm_supply_supplier-编辑")
	@ApiOperation(value="cm_supply_supplier-编辑", notes="cm_supply_supplier-编辑")
	@RequiresPermissions("supply:cm_supply_supplier:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmSupplySupplier cmSupplySupplier) {
		cmSupplySupplierService.updateById(cmSupplySupplier);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_supply_supplier-通过id删除")
	@ApiOperation(value="cm_supply_supplier-通过id删除", notes="cm_supply_supplier-通过id删除")
	@RequiresPermissions("supply:cm_supply_supplier:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmSupplySupplierService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_supply_supplier-批量删除")
	@ApiOperation(value="cm_supply_supplier-批量删除", notes="cm_supply_supplier-批量删除")
	@RequiresPermissions("supply:cm_supply_supplier:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmSupplySupplierService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_supply_supplier-通过id查询")
	@ApiOperation(value="cm_supply_supplier-通过id查询", notes="cm_supply_supplier-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmSupplySupplier> queryById(@RequestParam(name="id",required=true) String id) {
		CmSupplySupplier cmSupplySupplier = cmSupplySupplierService.getById(id);
		if(cmSupplySupplier==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmSupplySupplier);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmSupplySupplier
    */
    @RequiresPermissions("supply:cm_supply_supplier:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmSupplySupplier cmSupplySupplier) {
        return super.exportXls(request, cmSupplySupplier, CmSupplySupplier.class, "cm_supply_supplier");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("supply:cm_supply_supplier:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmSupplySupplier.class);
    }



	@PostMapping("/approve")
	@RequiresPermissions("supply:cm_supply_supplier:approve")
	public Result<?> approve(@RequestBody CmSupplySupplier cmSupplySupplier) {
		cmSupplySupplierService.approve(cmSupplySupplier);
		return Result.OK("审批成功!");
	}

}
