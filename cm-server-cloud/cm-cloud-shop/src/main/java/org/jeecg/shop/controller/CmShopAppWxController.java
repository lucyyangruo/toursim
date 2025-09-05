package org.jeecg.shop.controller;

import java.util.Arrays;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopAppWx;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.service.ICmShopAppWxService;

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
 * @Description: cm_shop_app_wx
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Api(tags="cm_shop_app_wx")
@RestController
@RequestMapping("/shop/cmShopAppWx")
@Slf4j
public class CmShopAppWxController extends JeecgController<CmShopAppWx, ICmShopAppWxService> {
	@Autowired
	private ICmShopAppWxService cmShopAppWxService;


	 /**
	  *   设置添加
	  *
	  * @param
	  * @return
	  */
	 @AutoLog(value = "cm_shop_app_wx-分页列表查询")
	 @ApiOperation(value="cm_shop_app_wx-分页列表查询", notes="cm_shop_app_wx-分页列表查询")
	 @GetMapping(value = "/list")
	 public Result<JSONObject> queryPageList() {
		 JSONObject vo = cmShopAppWxService.getShopAppWx();
		 return Result.OK(vo);
	 }

	
	/**
	 *   设置添加
	 *
	 * @param
	 * @return
	 */
	@AutoLog(value = "cm_shop_app_wx-添加")
	@ApiOperation(value="cm_shop_app_wx-添加", notes="cm_shop_app_wx-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody JSONObject jsonData) {
		cmShopAppWxService.saveShopAppWx(jsonData);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmShopAppWx
	 * @return
	 */
	@AutoLog(value = "cm_shop_app_wx-编辑")
	@ApiOperation(value="cm_shop_app_wx-编辑", notes="cm_shop_app_wx-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopAppWx cmShopAppWx) {
		cmShopAppWxService.updateById(cmShopAppWx);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_app_wx-通过id删除")
	@ApiOperation(value="cm_shop_app_wx-通过id删除", notes="cm_shop_app_wx-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopAppWxService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_app_wx-批量删除")
	@ApiOperation(value="cm_shop_app_wx-批量删除", notes="cm_shop_app_wx-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopAppWxService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_app_wx-通过id查询")
	@ApiOperation(value="cm_shop_app_wx-通过id查询", notes="cm_shop_app_wx-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopAppWx> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopAppWx cmShopAppWx = cmShopAppWxService.getById(id);
		if(cmShopAppWx==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopAppWx);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopAppWx
    */
    @RequiresPermissions("shop:cm_shop_app_wx:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopAppWx cmShopAppWx) {
        return super.exportXls(request, cmShopAppWx, CmShopAppWx.class, "cm_shop_app_wx");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_app_wx:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopAppWx.class);
    }

}
