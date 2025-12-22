package org.jeecg.supply.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.supply.entity.CmSupplyProductArchive;
import org.jeecg.supply.params.CmSupplyProductArchiveParam;
import org.jeecg.supply.service.ICmSupplyProductArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
@Api(tags="商品档案")
@RestController
@RequestMapping("/supply/cmSupplyProductArchive")
@Slf4j
public class CmSupplyProductArchiveController extends JeecgController<CmSupplyProductArchive, ICmSupplyProductArchiveService> {
	@Autowired
	private ICmSupplyProductArchiveService cmSupplyProductArchiveService;

	/**
	 * 分页列表查询
	 *
	 * @param cmSupplyProductArchive
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "商品档案-分页列表查询")
	@ApiOperation(value="商品档案-分页列表查询", notes="商品档案-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmSupplyProductArchiveParam>> queryPageList(CmSupplyProductArchive cmSupplyProductArchive,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		// QueryWrapper<CmSupplyProductArchive> queryWrapper = QueryGenerator.initQueryWrapper(cmSupplyProductArchive, req.getParameterMap());
		Page<CmSupplyProductArchive> page = new Page<>(pageNo, pageSize);
		// IPage<CmSupplyProductArchive> pageList = cmSupplyProductArchiveService.page(page, queryWrapper);
		IPage<CmSupplyProductArchiveParam> pageList = cmSupplyProductArchiveService.getPage(page, cmSupplyProductArchive);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmSupplyProductArchive
	 * @return
	 */
	@AutoLog(value = "商品档案-添加")
	@ApiOperation(value="商品档案-添加", notes="商品档案-添加")
	@RequiresPermissions("supply:cm_Supply_product_archive:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmSupplyProductArchive cmSupplyProductArchive) {
		cmSupplyProductArchiveService.save(cmSupplyProductArchive);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmSupplyProductArchive
	 * @return
	 */
	@AutoLog(value = "商品档案-编辑")
	@ApiOperation(value="商品档案-编辑", notes="商品档案-编辑")
	@RequiresPermissions("supply:cm_Supply_product_archive:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmSupplyProductArchive cmSupplyProductArchive) {
		cmSupplyProductArchiveService.updateById(cmSupplyProductArchive);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "商品档案-通过id删除")
	@ApiOperation(value="商品档案-通过id删除", notes="商品档案-通过id删除")
	@RequiresPermissions("supply:cm_Supply_product_archive:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmSupplyProductArchiveService.removeById(id);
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
	@RequiresPermissions("supply:cm_Supply_product_archive:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmSupplyProductArchiveService.removeByIds(Arrays.asList(ids.split(",")));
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
	public Result<CmSupplyProductArchive> queryById(@RequestParam(name="id",required=true) String id) {
		CmSupplyProductArchive cmSupplyProductArchive = cmSupplyProductArchiveService.getById(id);
		if(cmSupplyProductArchive==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmSupplyProductArchive);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmSupplyProductArchive
    */
    @RequiresPermissions("supply:cm_Supply_product_archive:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmSupplyProductArchive cmSupplyProductArchive) {
        return super.exportXls(request, cmSupplyProductArchive, CmSupplyProductArchive.class, "商品档案");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("Supply:cm_Supply_product_archive:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmSupplyProductArchive.class);
    }

}
