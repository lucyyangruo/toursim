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
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import org.jeecg.inventory.params.CmInventoryProductArchiveParam;
import org.jeecg.inventory.service.ICmInventoryProductArchiveService;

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
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
@Api(tags="商品档案")
@RestController
@RequestMapping("/inventory/cmInventoryProductArchive")
@Slf4j
public class CmInventoryProductArchiveController extends JeecgController<CmInventoryProductArchive, ICmInventoryProductArchiveService> {
	@Autowired
	private ICmInventoryProductArchiveService cmInventoryProductArchiveService;

	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryProductArchive
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "商品档案-分页列表查询")
	@ApiOperation(value="商品档案-分页列表查询", notes="商品档案-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmInventoryProductArchiveParam>> queryPageList(CmInventoryProductArchive cmInventoryProductArchive,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmInventoryProductArchive> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryProductArchive, req.getParameterMap());
		Page<CmInventoryProductArchive> page = new Page<>(pageNo, pageSize);
		// IPage<CmInventoryProductArchive> pageList = cmInventoryProductArchiveService.page(page, queryWrapper);
		IPage<CmInventoryProductArchiveParam> pageList = cmInventoryProductArchiveService.getPage(page, cmInventoryProductArchive);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmInventoryProductArchive
	 * @return
	 */
	@AutoLog(value = "商品档案-添加")
	@ApiOperation(value="商品档案-添加", notes="商品档案-添加")
	@RequiresPermissions("inventory:cm_inventory_product_archive:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryProductArchive cmInventoryProductArchive) {
		return cmInventoryProductArchiveService.add(cmInventoryProductArchive);
		// return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmInventoryProductArchive
	 * @return
	 */
	@AutoLog(value = "商品档案-编辑")
	@ApiOperation(value="商品档案-编辑", notes="商品档案-编辑")
	@RequiresPermissions("inventory:cm_inventory_product_archive:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryProductArchive cmInventoryProductArchive) {
		return cmInventoryProductArchiveService.update(cmInventoryProductArchive);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "商品档案-通过id删除")
	@ApiOperation(value="商品档案-通过id删除", notes="商品档案-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_product_archive:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryProductArchiveService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "商品档案-批量删除")
	@ApiOperation(value="商品档案-批量删除", notes="商品档案-批量删除")
	@RequiresPermissions("inventory:cm_inventory_product_archive:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryProductArchiveService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "商品档案-通过id查询")
	@ApiOperation(value="商品档案-通过id查询", notes="商品档案-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryProductArchive> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryProductArchive cmInventoryProductArchive = cmInventoryProductArchiveService.getById(id);
		if(cmInventoryProductArchive==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryProductArchive);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryProductArchive
    */
    @RequiresPermissions("inventory:cm_inventory_product_archive:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryProductArchive cmInventoryProductArchive) {
        return super.exportXls(request, cmInventoryProductArchive, CmInventoryProductArchive.class, "商品档案");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_product_archive:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventoryProductArchive.class);
    }

}
