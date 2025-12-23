package org.jeecg.inventory.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.annotation.DataIsolation;
import org.jeecg.inventory.entity.CmInventoryDeviceType;
import org.jeecg.inventory.service.ICmInventoryDeviceTypeService;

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
 * @Description: cm_inventory_device_type
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Api(tags="cm_inventory_device_type")
@RestController
@RequestMapping("/inventory/cmInventoryDeviceType")
@Slf4j
public class CmInventoryDeviceTypeController extends JeecgController<CmInventoryDeviceType, ICmInventoryDeviceTypeService> {
	@Autowired
	private ICmInventoryDeviceTypeService cmInventoryDeviceTypeService;

	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryDeviceType
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_device_type-分页列表查询")
	@ApiOperation(value="cm_inventory_device_type-分页列表查询", notes="cm_inventory_device_type-分页列表查询")
	@GetMapping(value = "/list")
	@DataIsolation
	public Result<IPage<CmInventoryDeviceType>> queryPageList(CmInventoryDeviceType cmInventoryDeviceType,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmInventoryDeviceType> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryDeviceType, req.getParameterMap());
		Page<CmInventoryDeviceType> page = new Page<>(pageNo, pageSize);
		IPage<CmInventoryDeviceType> pageList = cmInventoryDeviceTypeService.getPage(page, cmInventoryDeviceType);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmInventoryDeviceType
	 * @return
	 */
	@AutoLog(value = "cm_inventory_device_type-添加")
	@ApiOperation(value="cm_inventory_device_type-添加", notes="cm_inventory_device_type-添加")
	@RequiresPermissions("inventory:cm_inventory_device_type:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryDeviceType cmInventoryDeviceType) {
		// cmInventoryDeviceTypeService.save(cmInventoryDeviceType);
		return cmInventoryDeviceTypeService.add(cmInventoryDeviceType);
		// return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmInventoryDeviceType
	 * @return
	 */
	@AutoLog(value = "cm_inventory_device_type-编辑")
	@ApiOperation(value="cm_inventory_device_type-编辑", notes="cm_inventory_device_type-编辑")
	@RequiresPermissions("inventory:cm_inventory_device_type:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryDeviceType cmInventoryDeviceType) {
		return cmInventoryDeviceTypeService.update(cmInventoryDeviceType);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_inventory_device_type-通过id删除")
	@ApiOperation(value="cm_inventory_device_type-通过id删除", notes="cm_inventory_device_type-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_device_type:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryDeviceTypeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_inventory_device_type-批量删除")
	@ApiOperation(value="cm_inventory_device_type-批量删除", notes="cm_inventory_device_type-批量删除")
	@RequiresPermissions("inventory:cm_inventory_device_type:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryDeviceTypeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_device_type-通过id查询")
	@ApiOperation(value="cm_inventory_device_type-通过id查询", notes="cm_inventory_device_type-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryDeviceType> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryDeviceType cmInventoryDeviceType = cmInventoryDeviceTypeService.getById(id);
		if(cmInventoryDeviceType==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryDeviceType);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryDeviceType
    */
    @RequiresPermissions("inventory:cm_inventory_device_type:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryDeviceType cmInventoryDeviceType) {
        return super.exportXls(request, cmInventoryDeviceType, CmInventoryDeviceType.class, "cm_inventory_device_type");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_device_type:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventoryDeviceType.class);
    }

	 /**
	  * 下拉选项列表
	  */
	@GetMapping("/queryDeviceTypeList")
	public Result<?> queryDeviceTypeList(){
		List<CmInventoryDeviceType> y = cmInventoryDeviceTypeService.list(
				new QueryWrapper<CmInventoryDeviceType>().lambda()
						.eq(CmInventoryDeviceType::getEnable, "Y")
						.eq(CmInventoryDeviceType::getCreateBy, ((LoginUser) SecurityUtils.getSubject().getPrincipal()).getUsername())
		);
		return Result.ok(y);
	}


	 /*@GetMapping("/getDeviceTypeSelectList")
	 public Result<?> getDeviceTypeSelectList(){
		 LambdaQueryWrapper<CmInventoryDeviceType> wrapper = new QueryWrapper<CmInventoryDeviceType>()
				 .lambda()
				 .eq(CmInventoryDeviceType::getEnable, "Y")
				 .eq(CmInventoryDeviceType::getDelFlag, CommonConstant.DEL_FLAG_0);
		 List<CmInventoryDeviceType> y = cmInventoryDeviceTypeService.list(wrapper);
		 return Result.ok(y);
	 }*/

}
