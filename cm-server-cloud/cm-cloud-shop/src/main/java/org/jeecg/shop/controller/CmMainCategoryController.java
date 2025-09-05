package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmMainCategory;
import org.jeecg.shop.service.ICmMainCategoryService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 主营类别
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Api(tags="主营类别")
@RestController
@RequestMapping("/shop/cmMainCategory")
@Slf4j
public class CmMainCategoryController extends JeecgController<CmMainCategory, ICmMainCategoryService> {
	@Autowired
	private ICmMainCategoryService cmMainCategoryService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmMainCategory
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "主营类别-分页列表查询")
	@ApiOperation(value="主营类别-分页列表查询", notes="主营类别-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmMainCategory>> queryPageList(CmMainCategory cmMainCategory,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmMainCategory> queryWrapper = QueryGenerator.initQueryWrapper(cmMainCategory, req.getParameterMap());
		Page<CmMainCategory> page = new Page<CmMainCategory>(pageNo, pageSize);
		IPage<CmMainCategory> pageList = cmMainCategoryService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmMainCategory
	 * @return
	 */
	@AutoLog(value = "主营类别-添加")
	@ApiOperation(value="主营类别-添加", notes="主营类别-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmMainCategory cmMainCategory) {
		cmMainCategory.setDelFlag("0");
		cmMainCategoryService.save(cmMainCategory);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmMainCategory
	 * @return
	 */
	@AutoLog(value = "主营类别-编辑")
	@ApiOperation(value="主营类别-编辑", notes="主营类别-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmMainCategory cmMainCategory) {
		cmMainCategoryService.updateById(cmMainCategory);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "主营类别-通过id删除")
	@ApiOperation(value="主营类别-通过id删除", notes="主营类别-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmMainCategoryService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "主营类别-批量删除")
	@ApiOperation(value="主营类别-批量删除", notes="主营类别-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmMainCategoryService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "主营类别-通过id查询")
	@ApiOperation(value="主营类别-通过id查询", notes="主营类别-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmMainCategory> queryById(@RequestParam(name="id",required=true) String id) {
		CmMainCategory cmMainCategory = cmMainCategoryService.getById(id);
		if(cmMainCategory==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmMainCategory);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmMainCategory
    */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmMainCategory cmMainCategory) {
        return super.exportXls(request, cmMainCategory, CmMainCategory.class, "主营类别");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmMainCategory.class);
    }

}
