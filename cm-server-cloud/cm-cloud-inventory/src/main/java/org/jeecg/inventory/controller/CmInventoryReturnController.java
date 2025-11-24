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
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.entity.CmInventoryReturn;
import org.jeecg.inventory.service.ICmInventoryReturnService;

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
 * @Description: cm_inventory_return
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
@Api(tags="cm_inventory_return")
@RestController
@RequestMapping("/inventory/cmInventoryReturn")
@Slf4j
public class CmInventoryReturnController extends JeecgController<CmInventoryReturn, ICmInventoryReturnService> {
	@Autowired
	private ICmInventoryReturnService cmInventoryReturnService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryReturn
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_return-分页列表查询")
	@ApiOperation(value="cm_inventory_return-分页列表查询", notes="cm_inventory_return-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmInventoryReturn>> queryPageList(CmInventoryReturn cmInventoryReturn,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmInventoryReturn> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryReturn, req.getParameterMap());
		Page<CmInventoryReturn> page = new Page<CmInventoryReturn>(pageNo, pageSize);
		IPage<CmInventoryReturn> pageList = cmInventoryReturnService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmInventoryReturn
	 * @return
	 */
	@AutoLog(value = "cm_inventory_return-添加")
	@ApiOperation(value="cm_inventory_return-添加", notes="cm_inventory_return-添加")
	@RequiresPermissions("inventory:cm_inventory_return:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryReturn cmInventoryReturn) {
		cmInventoryReturn.setStatus("1");
		cmInventoryReturnService.save(cmInventoryReturn);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmInventoryReturn
	 * @return
	 */
	@AutoLog(value = "cm_inventory_return-编辑")
	@ApiOperation(value="cm_inventory_return-编辑", notes="cm_inventory_return-编辑")
	@RequiresPermissions("inventory:cm_inventory_return:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryReturn cmInventoryReturn) {
		cmInventoryReturnService.updateById(cmInventoryReturn);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_inventory_return-通过id删除")
	@ApiOperation(value="cm_inventory_return-通过id删除", notes="cm_inventory_return-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_return:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryReturnService.delete(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_inventory_return-批量删除")
	@ApiOperation(value="cm_inventory_return-批量删除", notes="cm_inventory_return-批量删除")
	@RequiresPermissions("inventory:cm_inventory_return:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryReturnService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_return-通过id查询")
	@ApiOperation(value="cm_inventory_return-通过id查询", notes="cm_inventory_return-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryReturn> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryReturn cmInventoryReturn = cmInventoryReturnService.getById(id);
		if(cmInventoryReturn==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryReturn);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryReturn
    */
    @RequiresPermissions("inventory:cm_inventory_return:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryReturn cmInventoryReturn) {
        return super.exportXls(request, cmInventoryReturn, CmInventoryReturn.class, "cm_inventory_return");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_return:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventoryReturn.class);
    }

	@PostMapping("/approval")
	public Result<?> approval(@RequestBody CmInventoryReturn cmInventoryReturn){
		if(cmInventoryReturn.getStatus().equals("6")){
			cmInventoryReturnService.outbound(cmInventoryReturn);
			return Result.error("提交成功");
		}
		cmInventoryReturnService.updateById(cmInventoryReturn);
		return Result.OK("提交成功");
	}

}
