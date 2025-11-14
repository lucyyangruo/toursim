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
import org.jeecg.inventory.entity.CmInventoryAgreement;
import org.jeecg.inventory.params.CmInventoryAgreementParam;
import org.jeecg.inventory.service.ICmInventoryAgreementService;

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
 * @Description: cm_inventory_agreement
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Api(tags="cm_inventory_agreement")
@RestController
@RequestMapping("/inventory/cmInventoryAgreement")
@Slf4j
public class CmInventoryAgreementController extends JeecgController<CmInventoryAgreement, ICmInventoryAgreementService> {
	@Autowired
	private ICmInventoryAgreementService cmInventoryAgreementService;

	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryAgreement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_agreement-分页列表查询")
	@ApiOperation(value="cm_inventory_agreement-分页列表查询", notes="cm_inventory_agreement-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmInventoryAgreementParam>> queryPageList(CmInventoryAgreementParam cmInventoryAgreement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmInventoryAgreement> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryAgreement, req.getParameterMap());
		Page<CmInventoryAgreement> page = new Page<>(pageNo, pageSize);
		IPage<CmInventoryAgreementParam> pageList = cmInventoryAgreementService.getPage(page, cmInventoryAgreement);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmInventoryAgreement
	 * @return
	 */
	@AutoLog(value = "cm_inventory_agreement-添加")
	@ApiOperation(value="cm_inventory_agreement-添加", notes="cm_inventory_agreement-添加")
	@RequiresPermissions("inventory:cm_inventory_agreement:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryAgreement cmInventoryAgreement) {
		cmInventoryAgreementService.save(cmInventoryAgreement);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmInventoryAgreement
	 * @return
	 */
	@AutoLog(value = "cm_inventory_agreement-编辑")
	@ApiOperation(value="cm_inventory_agreement-编辑", notes="cm_inventory_agreement-编辑")
	@RequiresPermissions("inventory:cm_inventory_agreement:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryAgreement cmInventoryAgreement) {
		cmInventoryAgreementService.updateById(cmInventoryAgreement);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_inventory_agreement-通过id删除")
	@ApiOperation(value="cm_inventory_agreement-通过id删除", notes="cm_inventory_agreement-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_agreement:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryAgreementService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_inventory_agreement-批量删除")
	@ApiOperation(value="cm_inventory_agreement-批量删除", notes="cm_inventory_agreement-批量删除")
	@RequiresPermissions("inventory:cm_inventory_agreement:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryAgreementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_agreement-通过id查询")
	@ApiOperation(value="cm_inventory_agreement-通过id查询", notes="cm_inventory_agreement-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryAgreement> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryAgreement cmInventoryAgreement = cmInventoryAgreementService.getById(id);
		if(cmInventoryAgreement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryAgreement);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryAgreement
    */
    @RequiresPermissions("inventory:cm_inventory_agreement:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryAgreement cmInventoryAgreement) {
        return super.exportXls(request, cmInventoryAgreement, CmInventoryAgreement.class, "cm_inventory_agreement");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_agreement:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventoryAgreement.class);
    }

}
