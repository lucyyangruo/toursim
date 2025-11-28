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
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.CommonUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.entity.ShopUserPoints;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.service.IShopUserPointsService;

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
 * @Description: 用户积分变动记录
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Api(tags="用户积分变动记录")
@RestController
@RequestMapping("/shop/shopUserPoints")
@Slf4j
public class ShopUserPointsController extends JeecgController<ShopUserPoints, IShopUserPointsService> {
	@Autowired
	private IShopUserPointsService shopUserPointsService;
	 @Autowired
	 private ICmShopUserService cmShopUserService;
	/**
	 * 分页列表查询
	 *
	 * @param shopUserPoints
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "用户积分变动记录-分页列表查询")
	@ApiOperation(value="用户积分变动记录-分页列表查询", notes="用户积分变动记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ShopUserPoints>> queryPageList(ShopUserPoints shopUserPoints,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ShopUserPoints> queryWrapper = QueryGenerator.initQueryWrapper(shopUserPoints, req.getParameterMap());
		Page<ShopUserPoints> page = new Page<ShopUserPoints>(pageNo, pageSize);
		IPage<ShopUserPoints> pageList = shopUserPointsService.page(page, queryWrapper);
		pageList.getRecords().forEach(item -> {
			LambdaQueryWrapper<CmShopUser> userQueryWrapper = new LambdaQueryWrapper<>();
			userQueryWrapper.eq(CmShopUser::getId,item.getUserId());
			CmShopUser user = cmShopUserService.getOne(userQueryWrapper);
			item.setName(user.getNickname());
			item.setWxtx(user.getAvatarurl());
		});
		return Result.OK(pageList);
	}
	@ApiOperation(value="当前登录用户积分变动记录-分页列表查询", notes="用户积分变动记录-分页列表查询")
	@GetMapping(value = "/getCurrentUserPointsRecord")
	public Result<IPage<ShopUserPoints>> getCurrentUserPointsRecord(ShopUserPoints shopUserPoints,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		//获取当前登录用户
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		shopUserPoints.setUserId(sysUser.getId());
		QueryWrapper<ShopUserPoints> queryWrapper = QueryGenerator.initQueryWrapper(shopUserPoints, req.getParameterMap());
		Page<ShopUserPoints> page = new Page<ShopUserPoints>(pageNo, pageSize);
		IPage<ShopUserPoints> pageList = shopUserPointsService.page(page, queryWrapper);
		pageList.getRecords().forEach(item -> {
			CmShopUser user = cmShopUserService.getById(sysUser.getId());
			item.setName(user.getNickname());
			item.setWxtx(user.getAvatarurl());
		});
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param shopUserPoints
	 * @return
	 */
	@AutoLog(value = "用户积分变动记录-添加")
	@ApiOperation(value="用户积分变动记录-添加", notes="用户积分变动记录-添加")
	@RequiresPermissions("shop:cm_shop_user_points:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ShopUserPoints shopUserPoints) {
		shopUserPointsService.save(shopUserPoints);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param shopUserPoints
	 * @return
	 */
	@AutoLog(value = "用户积分变动记录-编辑")
	@ApiOperation(value="用户积分变动记录-编辑", notes="用户积分变动记录-编辑")
	@RequiresPermissions("shop:cm_shop_user_points:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ShopUserPoints shopUserPoints) {
		shopUserPointsService.updateById(shopUserPoints);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用户积分变动记录-通过id删除")
	@ApiOperation(value="用户积分变动记录-通过id删除", notes="用户积分变动记录-通过id删除")
	@RequiresPermissions("shop:cm_shop_user_points:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		shopUserPointsService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用户积分变动记录-批量删除")
	@ApiOperation(value="用户积分变动记录-批量删除", notes="用户积分变动记录-批量删除")
	@RequiresPermissions("shop:cm_shop_user_points:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.shopUserPointsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "用户积分变动记录-通过id查询")
	@ApiOperation(value="用户积分变动记录-通过id查询", notes="用户积分变动记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ShopUserPoints> queryById(@RequestParam(name="id",required=true) String id) {
		ShopUserPoints shopUserPoints = shopUserPointsService.getById(id);
		if(shopUserPoints==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(shopUserPoints);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param shopUserPoints
    */
    @RequiresPermissions("shop:cm_shop_user_points:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ShopUserPoints shopUserPoints) {
        return super.exportXls(request, shopUserPoints, ShopUserPoints.class, "用户积分变动记录");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_user_points:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ShopUserPoints.class);
    }

}
