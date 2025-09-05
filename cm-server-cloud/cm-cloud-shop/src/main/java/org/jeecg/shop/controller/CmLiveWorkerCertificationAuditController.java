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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.entity.CmLiveWorkerCertificationAudit;
import org.jeecg.shop.service.ICmLiveServeProviderService;
import org.jeecg.shop.service.ICmLiveWorkerCertificationAuditService;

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
 * @Description: 服务人员认证
 * @Author: jeecg-boot
 * @Date:   2024-09-06
 * @Version: V1.0
 */
@Api(tags="服务人员认证")
@RestController
@RequestMapping("/shop/cmLiveWorkerCertificationAudit")
@Slf4j
public class CmLiveWorkerCertificationAuditController extends JeecgController<CmLiveWorkerCertificationAudit, ICmLiveWorkerCertificationAuditService> {
	@Autowired
	private ICmLiveWorkerCertificationAuditService cmLiveWorkerCertificationAuditService;
	 @Autowired
	 private ICmLiveServeProviderService cmLiveServeProviderService;

	/**
	 * 分页列表查询
	 *
	 * @param cmLiveWorkerCertificationAudit
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "服务人员认证-分页列表查询")
	@PermissionData(pageComponent = "business/shfw/authentication/CmLiveWorkerCertificationAuditList")
	@ApiOperation(value="服务人员认证-分页列表查询", notes="服务人员认证-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveWorkerCertificationAudit>> queryPageList(CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
//		LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
//		cmLiveWorkerCertificationAudit.setCreateBy(loginUser.getUsername());
		QueryWrapper<CmLiveWorkerCertificationAudit> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveWorkerCertificationAudit, req.getParameterMap());
		Page<CmLiveWorkerCertificationAudit> page = new Page<CmLiveWorkerCertificationAudit>(pageNo, pageSize);
		IPage<CmLiveWorkerCertificationAudit> pageList = cmLiveWorkerCertificationAuditService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmLiveWorkerCertificationAudit
	 * @return
	 */
	@AutoLog(value = "服务人员认证-添加")
	@ApiOperation(value="服务人员认证-添加", notes="服务人员认证-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit) {
		LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if (loginUser.getRoleCode().contains("storeUser")) {
			LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
					.eq(CmLiveServeProvider::getUserId, loginUser.getId());
			CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(query);
			cmLiveWorkerCertificationAudit.setSupplierId(liveServeProvider.getSupplierId());
		}else{
			cmLiveWorkerCertificationAudit.setSupplierId(loginUser.getId());
		}
		cmLiveWorkerCertificationAudit.setDelFlag(CommonConstant.DEL_FLAG_0);
		cmLiveWorkerCertificationAuditService.save(cmLiveWorkerCertificationAudit);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑/审批
	 *
	 * @param cmLiveWorkerCertificationAudit
	 * @return
	 */
	@AutoLog(value = "服务人员认证-编辑/审批")
	@ApiOperation(value="服务人员认证-编辑", notes="服务人员认证-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit) {
		cmLiveWorkerCertificationAuditService.examine(cmLiveWorkerCertificationAudit);
		return Result.OK("操作成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "服务人员认证-通过id删除")
	@ApiOperation(value="服务人员认证-通过id删除", notes="服务人员认证-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveWorkerCertificationAuditService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "服务人员认证-批量删除")
	@ApiOperation(value="服务人员认证-批量删除", notes="服务人员认证-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveWorkerCertificationAuditService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "服务人员认证-通过id查询")
	@ApiOperation(value="服务人员认证-通过id查询", notes="服务人员认证-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveWorkerCertificationAudit> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit = cmLiveWorkerCertificationAuditService.getById(id);
		if(cmLiveWorkerCertificationAudit==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveWorkerCertificationAudit);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveWorkerCertificationAudit
    */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit) {
        return super.exportXls(request, cmLiveWorkerCertificationAudit, CmLiveWorkerCertificationAudit.class, "服务人员认证");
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
        return super.importExcel(request, response, CmLiveWorkerCertificationAudit.class);
    }

}
