package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.CmShopApp;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.entity.CmShopTourismProduct;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.service.ICmShopAppService;

import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.service.ICmShopProductService;
import org.jeecg.shop.service.ICmShopTourismProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: cm_shop_app
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Api(tags="cm_shop_app")
@RestController
@RequestMapping("/shop/cmShopApp")
@Slf4j
public class CmShopAppController extends JeecgController<CmShopApp, ICmShopAppService> {

	@Autowired
	private ICmShopAppService cmShopAppService;

	 /**
	  *   设置添加
	  *
	  * @param
	  * @return
	  */
	 @GetMapping(value = "/list")
	 @ApiOperation(value="pay-查询", notes="pay-查询")
	 public Result<CmShopApp> queryPageList() {
		 CmShopApp shopApp = cmShopAppService.getShopApp(SettingEnum.APPPAY.getKey());
		 return Result.OK(shopApp);
	 }


	/**
	 *   添加
	 *
	 * @param cmShopApp
	 * @return
	 */
	@AutoLog(value = "cm_shop_app-添加")
	@ApiOperation(value="cm_shop_app-添加", notes="cm_shop_app-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopApp cmShopApp) {
		if(cmShopAppService.saveApp(cmShopApp)){
			return Result.OK("添加成功！");
		}else {
			return Result.error("添加失败");
		}
	}

	/**
	 *  编辑
	 *
	 * @param cmShopApp
	 * @return
	 */
	@AutoLog(value = "cm_shop_app-编辑")
	@ApiOperation(value="cm_shop_app-编辑", notes="cm_shop_app-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopApp cmShopApp) {
		cmShopAppService.updateById(cmShopApp);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_app-通过id删除")
	@ApiOperation(value="cm_shop_app-通过id删除", notes="cm_shop_app-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopAppService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_app-批量删除")
	@ApiOperation(value="cm_shop_app-批量删除", notes="cm_shop_app-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopAppService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_app-通过id查询")
	@ApiOperation(value="cm_shop_app-通过id查询", notes="cm_shop_app-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopApp> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopApp cmShopApp = cmShopAppService.getById(id);
		if(cmShopApp==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopApp);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopApp
    */
    @RequiresPermissions("shop:cm_shop_app:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopApp cmShopApp) {
        return super.exportXls(request, cmShopApp, CmShopApp.class, "cm_shop_app");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_app:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopApp.class);
    }

}
