package org.jeecg.shop.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.common.system.vo.RechargeNotifyBizVO;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.vo.CmShopUserVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.swing.*;
import java.util.Arrays;

 /**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Api(tags="移动端商城用户信息")
@RestController
@RequestMapping("/shop/cmShopUser")
@Slf4j
public class CmShopUserController extends JeecgController<CmShopUser, ICmShopUserService> {
	@Autowired
	private ICmShopUserService cmShopUserService;

	/**
	 * 分页列表查询
	 *
	 * @param cmShopUser
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "移动端商城用户信息-分页列表查询")
	@ApiOperation(value="移动端商城用户信息-分页列表查询", notes="移动端商城用户信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopUser>> queryPageList(CmShopUser cmShopUser,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopUser> queryWrapper = QueryGenerator.initQueryWrapper(cmShopUser, req.getParameterMap());
		Page<CmShopUser> page = new Page<CmShopUser>(pageNo, pageSize);
		IPage<CmShopUser> pageList = cmShopUserService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmShopUser
	 * @return
	 */
	@AutoLog(value = "移动端商城用户信息-添加")
	@ApiOperation(value="移动端商城用户信息-添加", notes="移动端商城用户信息-添加")
	@RequiresPermissions("shop:cm_shop_user:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopUser cmShopUser) {
		cmShopUserService.save(cmShopUser);
		return Result.OK("添加成功！");
	}

	 /**
	  * 新增app用户
	  * @param shopUserModel
	  * @return Result<String>
	  * @author hanbin
	  * @date 2024/9/19 16:56
	  */
	 @AutoLog(value = "移动端商城用户信息-添加")
	 @PostMapping(value = "/addShopUser")
	 public Result<String> addShopUser(@RequestBody CmShopUserModel shopUserModel) {
		 CmShopUser shopUser = cmShopUserService.getById(shopUserModel.getId());
		 if ( shopUser != null){
			 String openId = shopUser.getOpenId();
			 if (openId == null || "".equals(openId)){
				 openId = shopUserModel.getOpenId();
				 shopUser.setOpenId(shopUserModel.getOpenId());
				 cmShopUserService.updateById(shopUser);
				 return Result.OK("绑定！");
			 }else{
				 if(openId.equals(shopUserModel.getOpenId())){
					 return Result.OK("已存在用户！");
				 }else{

					 return Result.OK("无法绑定！");
				 }
			 }

		 }
		 shopUser = new CmShopUser();
		 BeanUtils.copyProperties(shopUserModel, shopUser);
		 cmShopUserService.save(shopUser);
		 return Result.OK("添加成功！");
	 }

	/**
	 *  编辑
	 *
	 * @param cmShopUser
	 * @return
	 */
	@AutoLog(value = "移动端商城用户信息-编辑")
	@ApiOperation(value="移动端商城用户信息-编辑", notes="移动端商城用户信息-编辑")
	@RequiresPermissions("shop:cm_shop_user:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopUser cmShopUser) {
		cmShopUserService.updateById(cmShopUser);
		return Result.OK("编辑成功!");
	}

	 /**
	  *  编辑
	  *
	  * @param cmShopUserModel
	  * @return
	  */
	 @RequestMapping(value = "/editShopUser", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> editShopUser(@RequestBody CmShopUserModel cmShopUserModel) {
		 CmShopUser shopUser = new CmShopUser();
		 BeanUtils.copyProperties(cmShopUserModel, shopUser);
		 cmShopUserService.updateById(shopUser);
		 return Result.OK("编辑成功!");
	 }

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "移动端商城用户信息-通过id删除")
	@ApiOperation(value="移动端商城用户信息-通过id删除", notes="移动端商城用户信息-通过id删除")
	@RequiresPermissions("shop:cm_shop_user:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopUserService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "移动端商城用户信息-批量删除")
	@ApiOperation(value="移动端商城用户信息-批量删除", notes="移动端商城用户信息-批量删除")
	@RequiresPermissions("shop:cm_shop_user:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopUserService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过openid查询
	 *
	 * @param id
	 * @return
	 */
	@ApiOperation(value="移动端商城用户信息-通过id查询", notes="移动端商城用户信息-通过id查询")
	@GetMapping(value = "/queryByopenId")
	@IgnoreAuth
	public Result<CmShopUser> queryByopenId(@RequestParam(name="id",required=true) String id) {
		LambdaQueryWrapper<CmShopUser> queryWrapper = new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getOpenId, id);
		CmShopUser cmShopUser = cmShopUserService.getOne(queryWrapper);
		if(cmShopUser==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopUser);
	}

	/**
	 * 通过unionId查询
	 *
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/queryUnionId")
	public Result<CmShopUser> queryUnionId(@RequestParam(name="id",required=true) String id) {
		LambdaQueryWrapper<CmShopUser> queryWrapper = new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getUnionId, id);
		CmShopUser cmShopUser = cmShopUserService.getOne(queryWrapper);
		if(cmShopUser==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopUser);
	}

	 /**
	  * 通过id查询
	  *
	  * @param id
	  * @return
	  */
	 //@AutoLog(value = "移动端商城用户信息-通过id查询")
	 @ApiOperation(value="移动端商城用户信息-通过id查询", notes="移动端商城用户信息-通过id查询")
	 @GetMapping(value = "/queryById")
	 public Result<CmShopUser> queryById(@RequestParam(name="id",required=true) String id) {
		 CmShopUser cmShopUser = cmShopUserService.getById(id);
		 if(cmShopUser==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(cmShopUser);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopUser
    */
    @RequiresPermissions("shop:cm_shop_user:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopUser cmShopUser) {
        return super.exportXls(request, cmShopUser, CmShopUser.class, "移动端商城用户信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_user:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopUser.class);
    }

	@PostMapping(value = "/recharge")
	@RequiresPermissions("shop:cm_shop_user:recharge")
	public Result recharge(@RequestBody JSONObject jsonObject){
		Boolean recharge = cmShopUserService.recharge(jsonObject);
		if (!recharge){
			return Result.error("充值失败");
		}
		return Result.OK("充值成功");
	}


	 @GetMapping(value = "/queryShopUserByUserId")
	 public JSONObject queryShopUserByUserId(@RequestParam("userId")String userId){
		 return cmShopUserService.queryShopUserByUserId(userId);
	 }

	 /**
	  * 充值结果处理
	  * @param messageBody
	  * @return
	  */
	 @PostMapping(value = "/rechargeResultHandle")
	 public Result recharge(@RequestBody String messageBody){
		 Boolean recharge = cmShopUserService.rechargeResultHandle(messageBody);
		 if (!recharge){
			 return Result.error("充值失败");
		 }
		 return Result.OK("充值成功");
	 }

	 /**
	  * 储值卡订单核销结果处理
	  * @param messageBody
	  * @return
	  */
	 @PostMapping(value = "/prepaidCardPayResultHandle")
	 public Result prepaidCardsPay(@RequestBody String messageBody){
		 Boolean recharge = cmShopUserService.prepaidCardPayResultHandle(messageBody);
		 if (!recharge){
			 return Result.error("储值卡订单核销失败");
		 }
		 return Result.OK("储值卡订单核销成功");
	 }
}
