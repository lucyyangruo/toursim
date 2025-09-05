package org.jeecg.shop.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.service.ICmLiveServeProviderService;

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
 * @Description: cm_live_serve_provider
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
@Api(tags="cm_live_serve_provider")
@RestController
@RequestMapping("/shop/cmLiveServeProvider")
@Slf4j
public class CmLiveServeProviderController extends JeecgController<CmLiveServeProvider, ICmLiveServeProviderService> {
	@Autowired
	private ICmLiveServeProviderService cmLiveServeProviderService;

	/**
	 * 分页列表查询
	 *
	 * @param cmLiveServeProvider
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_live_serve_provider-分页列表查询")
	@PermissionData(pageComponent = "business/shfw/servicePerson/CmLiveServeProviderList")
	@ApiOperation(value="cm_live_serve_provider-分页列表查询", notes="cm_live_serve_provider-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveServeProvider>> queryPageList(CmLiveServeProvider cmLiveServeProvider,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmLiveServeProvider> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServeProvider, req.getParameterMap());
		Page<CmLiveServeProvider> page = new Page<CmLiveServeProvider>(pageNo, pageSize);
		IPage<CmLiveServeProvider> pageList = cmLiveServeProviderService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmLiveServeProvider
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_provider-添加")
	@ApiOperation(value="cm_live_serve_provider-添加", notes="cm_live_serve_provider-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveServeProvider cmLiveServeProvider) {
		cmLiveServeProvider.setDelFlag(0);
		cmLiveServeProviderService.save(cmLiveServeProvider);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmLiveServeProvider
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_provider-编辑")
	@ApiOperation(value="cm_live_serve_provider-编辑", notes="cm_live_serve_provider-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveServeProvider cmLiveServeProvider) {
		cmLiveServeProvider.setSettingsStatus("1");
		cmLiveServeProviderService.updateById(cmLiveServeProvider);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_provider-通过id删除")
	@ApiOperation(value="cm_live_serve_provider-通过id删除", notes="cm_live_serve_provider-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveServeProviderService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_provider-批量删除")
	@ApiOperation(value="cm_live_serve_provider-批量删除", notes="cm_live_serve_provider-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveServeProviderService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_live_serve_provider-通过id查询")
	@ApiOperation(value="cm_live_serve_provider-通过id查询", notes="cm_live_serve_provider-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveServeProvider> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(id);
		if(cmLiveServeProvider==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveServeProvider);
	}

	 /**
	  * 通过userid查询
	  *
	  * @param userId
	  * @return
	  */
	 @GetMapping(value = "/queryByUserId")
	 public Result<CmLiveServeProvider> queryByUserId(@RequestParam(name="id",required=true) String userId) {
		 QueryWrapper queryWrapper = new QueryWrapper();
		 queryWrapper.eq("user_id", userId);
		 CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getOne(queryWrapper);
		 if(cmLiveServeProvider==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(cmLiveServeProvider);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveServeProvider
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveServeProvider cmLiveServeProvider) {
        return super.exportXls(request, cmLiveServeProvider, CmLiveServeProvider.class, "cm_live_serve_provider");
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
        return super.importExcel(request, response, CmLiveServeProvider.class);
    }

}
