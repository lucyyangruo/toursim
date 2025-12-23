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
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.annotation.DataIsolation;
import org.jeecg.inventory.entity.CmInventorySupplier;
import org.jeecg.inventory.service.ICmInventorySupplierService;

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
 * @Description: cm_inventory_supplier
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Api(tags="cm_inventory_supplier")
@RestController
@RequestMapping("/inventory/cmInventorySupplier")
@Slf4j
public class CmInventorySupplierController extends JeecgController<CmInventorySupplier, ICmInventorySupplierService> {
	@Autowired
	private ICmInventorySupplierService cmInventorySupplierService;

	/**
	 * 分页列表查询
	 *
	 * @param cmInventorySupplier
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_supplier-分页列表查询")
	@ApiOperation(value="cm_inventory_supplier-分页列表查询", notes="cm_inventory_supplier-分页列表查询")
	@GetMapping(value = "/list")
	@DataIsolation
	public Result<IPage<CmInventorySupplier>> queryPageList(CmInventorySupplier cmInventorySupplier,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmInventorySupplier> queryWrapper = QueryGenerator.initQueryWrapper(cmInventorySupplier, req.getParameterMap());
		Page<CmInventorySupplier> page = new Page<>(pageNo, pageSize);
		IPage<CmInventorySupplier> pageList = cmInventorySupplierService.getPage(page, cmInventorySupplier);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmInventorySupplier
	 * @return
	 */
	@AutoLog(value = "cm_inventory_supplier-添加")
	@ApiOperation(value="cm_inventory_supplier-添加", notes="cm_inventory_supplier-添加")
	@RequiresPermissions("inventory:cm_inventory_supplier:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventorySupplier cmInventorySupplier) {
		return cmInventorySupplierService.add(cmInventorySupplier);
		// return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmInventorySupplier
	 * @return
	 */
	@AutoLog(value = "cm_inventory_supplier-编辑")
	@ApiOperation(value="cm_inventory_supplier-编辑", notes="cm_inventory_supplier-编辑")
	@RequiresPermissions("inventory:cm_inventory_supplier:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventorySupplier cmInventorySupplier) {
		return cmInventorySupplierService.update(cmInventorySupplier);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_inventory_supplier-通过id删除")
	@ApiOperation(value="cm_inventory_supplier-通过id删除", notes="cm_inventory_supplier-通过id删除")
	@RequiresPermissions("inventory:cm_inventory_supplier:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventorySupplierService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_inventory_supplier-批量删除")
	@ApiOperation(value="cm_inventory_supplier-批量删除", notes="cm_inventory_supplier-批量删除")
	@RequiresPermissions("inventory:cm_inventory_supplier:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventorySupplierService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_supplier-通过id查询")
	@ApiOperation(value="cm_inventory_supplier-通过id查询", notes="cm_inventory_supplier-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventorySupplier> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventorySupplier cmInventorySupplier = cmInventorySupplierService.getById(id);
		if(cmInventorySupplier==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventorySupplier);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventorySupplier
    */
    @RequiresPermissions("inventory:cm_inventory_supplier:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventorySupplier cmInventorySupplier) {
        return super.exportXls(request, cmInventorySupplier, CmInventorySupplier.class, "cm_inventory_supplier");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("inventory:cm_inventory_supplier:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmInventorySupplier.class);
    }

	@GetMapping("/querySupplierList")
	public Result<?> querySupplierList(CmInventorySupplier cmInventorySupplier){
		// List<CmInventorySupplier> list = cmInventorySupplierService.list(
		// 		new QueryWrapper<>(cmInventorySupplier).lambda()
		// 				.select(CmInventorySupplier::getId,CmInventorySupplier::getName)
		// );
		LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		List<CmInventorySupplier> list = cmInventorySupplierService.list(
				new LambdaQueryWrapper<CmInventorySupplier>()
						.eq(CmInventorySupplier::getCreateBy,user.getUsername())

		);
		return Result.ok(list);
	}

}
