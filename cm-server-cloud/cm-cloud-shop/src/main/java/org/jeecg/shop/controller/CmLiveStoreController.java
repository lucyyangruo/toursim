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
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.entity.CmLiveStore;
import org.jeecg.shop.entity.CmLiveStoreClerk;
import org.jeecg.shop.service.ICmLiveServeProviderService;
import org.jeecg.shop.service.ICmLiveStoreService;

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
 * @Description: 商家门店信息
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
@Api(tags="商家门店信息")
@RestController
@RequestMapping("/shop/cmLiveStore")
@Slf4j
public class CmLiveStoreController extends JeecgController<CmLiveStore, ICmLiveStoreService> {
	@Autowired
	private ICmLiveStoreService cmLiveStoreService;
	 @Autowired
	 private ISysBaseAPI sysBaseAPI;
	 @Autowired
	 private ICmLiveServeProviderService cmLiveServeProviderService;

	/**
	 * 分页列表查询
	 *
	 * @param cmLiveStore
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "商家门店信息-分页列表查询")
	@ApiOperation(value="商家门店信息-分页列表查询", notes="商家门店信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveStore>> queryPageList(CmLiveStore cmLiveStore,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		cmLiveStore.setShopSupplierId(sysUser.getId());
		QueryWrapper<CmLiveStore> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveStore, req.getParameterMap());
		Page<CmLiveStore> page = new Page<CmLiveStore>(pageNo, pageSize);
		IPage<CmLiveStore> pageList = cmLiveStoreService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmLiveStore
	 * @return
	 */
	@AutoLog(value = "商家门店信息-添加")
	@ApiOperation(value="商家门店信息-添加", notes="商家门店信息-添加")
	@RequiresPermissions("shop:cm_live_store:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveStore cmLiveStore) {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		cmLiveStore.setShopSupplierId(sysUser.getId());
		if(StringUtils.isNotEmpty(cmLiveStore.getLinkman())){
			CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getById(cmLiveStore.getLinkman());
			sysBaseAPI.createDefaultRoleUser("storeUser",liveServeProvider.getCode(),"", "");
		}
		cmLiveStoreService.save(cmLiveStore);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmLiveStore
	 * @return
	 */
	@AutoLog(value = "商家门店信息-编辑")
	@ApiOperation(value="商家门店信息-编辑", notes="商家门店信息-编辑")
	@RequiresPermissions("shop:cm_live_store:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveStore cmLiveStore) {
		CmLiveStore liveStore = cmLiveStoreService.getById(cmLiveStore.getId());
		if(StringUtils.isNotEmpty(cmLiveStore.getLinkman()) && StringUtils.isEmpty(liveStore.getLinkman())){
			CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getById(cmLiveStore.getLinkman());
			sysBaseAPI.createDefaultRoleUser("storeUser",liveServeProvider.getCode(),"", "");
		}else if(StringUtils.isNotEmpty(cmLiveStore.getLinkman()) && StringUtils.isNotEmpty(liveStore.getLinkman())){
			CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(liveStore.getLinkman());
			sysBaseAPI.removeRoleUser("storeUser", cmLiveServeProvider.getUserId(),cmLiveServeProvider.getCode());
			sysBaseAPI.createDefaultRoleUser("storeUser",cmLiveServeProvider.getCode(),"", "");
		}
		cmLiveStoreService.updateById(cmLiveStore);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "商家门店信息-通过id删除")
	@ApiOperation(value="商家门店信息-通过id删除", notes="商家门店信息-通过id删除")
	@RequiresPermissions("shop:cm_live_store:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveStoreService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "商家门店信息-批量删除")
	@ApiOperation(value="商家门店信息-批量删除", notes="商家门店信息-批量删除")
	@RequiresPermissions("shop:cm_live_store:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveStoreService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "商家门店信息-通过id查询")
	@ApiOperation(value="商家门店信息-通过id查询", notes="商家门店信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveStore> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveStore cmLiveStore = cmLiveStoreService.getById(id);
		if(cmLiveStore==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveStore);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveStore
    */
    @RequiresPermissions("shop:cm_live_store:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveStore cmLiveStore) {
        return super.exportXls(request, cmLiveStore, CmLiveStore.class, "商家门店信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_live_store:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmLiveStore.class);
    }

}
