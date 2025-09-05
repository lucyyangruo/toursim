package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmLiveServe;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.entity.CmLiveStore;
import org.jeecg.shop.entity.CmLiveStoreClerk;
import org.jeecg.shop.service.ICmLiveServeProviderService;
import org.jeecg.shop.service.ICmLiveServeService;
import org.jeecg.shop.service.ICmLiveStoreClerkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 服务信息
 * @Author: hanbin
 * @Date:   2024-09-18
 * @Version: V1.0
 */
@Api(tags="服务信息")
@RestController
@RequestMapping("/shop/cmLiveServe")
@Slf4j
public class CmLiveServeController extends JeecgController<CmLiveServe, ICmLiveServeService> {
	@Autowired
	private ICmLiveServeService cmLiveServeService;
	 @Autowired
	 private ICmLiveServeProviderService cmLiveServeProviderService;
	 @Autowired
	 private ICmLiveStoreClerkService cmLiveStoreClerkService;

	 @PermissionData(pageComponent = "business/shop/liveService/cmLiveServeList")
	 @ApiOperation(value="服务信息-分页列表查询", notes="服务信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveServe>> queryPageList(CmLiveServe cmLiveServe,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		 LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		QueryWrapper<CmLiveServe> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServe, req.getParameterMap());
		 if (loginUser.getRoleCode().contains("storeUser")) {
			 LambdaQueryWrapper<CmLiveStoreClerk> query = new LambdaQueryWrapper<>();
			 query.inSql(CmLiveStoreClerk::getUserId, "SELECT id FROM cm_live_serve_provider WHERE user_id = '" + loginUser.getId() + "'");
			 CmLiveStoreClerk cmLiveStoreClerk = cmLiveStoreClerkService.getOne(query);
			 queryWrapper.eq("store_id",cmLiveStoreClerk.getStoreId());
		 }
		Page<CmLiveServe> page = new Page<CmLiveServe>(pageNo, pageSize);
		IPage<CmLiveServe> pageList = cmLiveServeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmLiveServe
	 * @return
	 */
	@AutoLog(value = "服务信息-添加")
	@ApiOperation(value="服务信息-添加", notes="服务信息-添加")
	@RequiresPermissions("shop:cm_live_serve:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveServe cmLiveServe) {
		cmLiveServe.setDelFlag(CommonConstant.DEL_FLAG_0);
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if(sysUser.getRoleCode().contains("supplier")){
			cmLiveServe.setShopSupplierId(sysUser.getId());
		}else if(sysUser.getRoleCode().contains("storeUser")){
			LambdaQueryWrapper<CmLiveStoreClerk> query = new LambdaQueryWrapper<>();
			query.inSql(CmLiveStoreClerk::getUserId, "SELECT id FROM cm_live_serve_provider WHERE user_id = '" + sysUser.getId() + "'");
			CmLiveStoreClerk cmLiveStoreClerk = cmLiveStoreClerkService.getOne(query);
			cmLiveServe.setStoreId(cmLiveStoreClerk.getStoreId());
			cmLiveServe.setShopSupplierId(cmLiveStoreClerk.getShopSupplierId());
		}else{
			throw new JeecgBootException("您不是商户或者门店负责人，无法添加服务信息");
		}
		cmLiveServeService.save(cmLiveServe);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmLiveServe
	 * @return
	 */
	@AutoLog(value = "服务信息-编辑")
	@ApiOperation(value="服务信息-编辑", notes="服务信息-编辑")
	@RequiresPermissions("shop:cm_live_serve:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveServe cmLiveServe) {
		cmLiveServeService.updateById(cmLiveServe);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "服务信息-通过id删除")
	@ApiOperation(value="服务信息-通过id删除", notes="服务信息-通过id删除")
	@RequiresPermissions("shop:cm_live_serve:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveServeService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "服务信息-批量删除")
	@ApiOperation(value="服务信息-批量删除", notes="服务信息-批量删除")
	@RequiresPermissions("shop:cm_live_serve:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveServeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "服务信息-通过id查询")
	@ApiOperation(value="服务信息-通过id查询", notes="服务信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveServe> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveServe cmLiveServe = cmLiveServeService.getById(id);
		if(cmLiveServe==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveServe);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveServe
    */
    @RequiresPermissions("shop:cm_live_serve:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveServe cmLiveServe) {
        return super.exportXls(request, cmLiveServe, CmLiveServe.class, "服务信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_live_serve:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmLiveServe.class);
    }
}
