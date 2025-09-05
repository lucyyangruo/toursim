package org.jeecg.shop.controller;

import java.io.IOException;
import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.shop.entity.CmShopGroupBuyingProduct;
import org.jeecg.shop.params.CmOrderParam;
import org.jeecg.shop.service.ICmShopGroupBuyingProductService;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.shop.vo.CmShopGroupBuyingProductVo;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 团购商品记录
 * @Author: jeecg-boot
 * @Date:   2025-04-18
 * @Version: V1.0
 */
@Api(tags="团购商品记录")
@RestController
@RequestMapping("/shop/cmShopGroupBuyingProduct")
@Slf4j
public class CmShopGroupBuyingProductController extends JeecgController<CmShopGroupBuyingProduct, ICmShopGroupBuyingProductService> {
	@Autowired
	private ICmShopGroupBuyingProductService cmShopGroupBuyingProductService;

	/**
	 * 分页列表查询
	 *
	 * @param cmShopGroupBuyingProduct
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "团购商品记录-分页列表查询")
	@ApiOperation(value="团购商品记录-分页列表查询", notes="团购商品记录-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopGroupBuyingProductVo>> queryPageList(CmShopGroupBuyingProductVo cmShopGroupBuyingProduct,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		Page<CmShopGroupBuyingProductVo> page = new Page<>(pageNo, pageSize);
		IPage<CmShopGroupBuyingProductVo> pageList = cmShopGroupBuyingProductService.list(page, cmShopGroupBuyingProduct);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmShopGroupBuyingProduct
	 * @return
	 */
	@AutoLog(value = "团购商品记录-添加")
	@ApiOperation(value="团购商品记录-添加", notes="团购商品记录-添加")
	@RequiresPermissions("shop:cm_shop_group_buying_product:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopGroupBuyingProduct cmShopGroupBuyingProduct) {
		cmShopGroupBuyingProduct.setDelFlag(CommonConstant.DEL_FLAG_0);
		return cmShopGroupBuyingProductService.add(cmShopGroupBuyingProduct);
		 // Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmShopGroupBuyingProduct
	 * @return
	 */
	@AutoLog(value = "团购商品记录-编辑")
	@ApiOperation(value="团购商品记录-编辑", notes="团购商品记录-编辑")
	@RequiresPermissions("shop:cm_shop_group_buying_product:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopGroupBuyingProduct cmShopGroupBuyingProduct) {
		cmShopGroupBuyingProductService.updateById(cmShopGroupBuyingProduct);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "团购商品记录-通过id删除")
	@ApiOperation(value="团购商品记录-通过id删除", notes="团购商品记录-通过id删除")
	@RequiresPermissions("shop:cm_shop_group_buying_product:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopGroupBuyingProductService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "团购商品记录-批量删除")
	@ApiOperation(value="团购商品记录-批量删除", notes="团购商品记录-批量删除")
	@RequiresPermissions("shop:cm_shop_group_buying_product:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopGroupBuyingProductService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "团购商品记录-通过id查询")
	@ApiOperation(value="团购商品记录-通过id查询", notes="团购商品记录-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopGroupBuyingProduct> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopGroupBuyingProduct cmShopGroupBuyingProduct = cmShopGroupBuyingProductService.getById(id);
		if(cmShopGroupBuyingProduct==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopGroupBuyingProduct);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopGroupBuyingProduct
    */
    @RequiresPermissions("shop:cm_shop_group_buying_product:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopGroupBuyingProduct cmShopGroupBuyingProduct) {
        return super.exportXls(request, cmShopGroupBuyingProduct, CmShopGroupBuyingProduct.class, "团购商品记录");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_group_buying_product:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopGroupBuyingProduct.class);
    }

	 /**
	  * 获取token
	  */
	 @GetMapping("/getToken")
     public Result<?> getToken(@RequestHeader("secret") String secret) {
		 return cmShopGroupBuyingProductService.getToken(secret);
	 }

	 /**
	  * 用户下单接口
	  * 拼单商品id、用户id、购买数量、优惠卷信息、价格
	  */
	 /*@PostMapping("/placeOrder")
	 public Result<?> placeOrder(@RequestBody CmOrderParam param) throws Exception {
		 return cmShopGroupBuyingProductService.placeOrder(param);
	 }

	 *//**
	  * 参加拼单接口
	  *//*
	 @PostMapping("/joinGroup")
	 public Result<?> joinGroup(@RequestBody CmOrderParam param) throws Exception {
		 return cmShopGroupBuyingProductService.joinGroup(param);
	 }

	 *//**
	  * 待支付订单调起支付
	  *//*
	 @PostMapping("/payment")
     public Result<?> payment(@RequestBody CmOrderParam param) throws Exception {
		 return cmShopGroupBuyingProductService.payment(param);
	 }*/

	 /**
	  * 订单详情接口
	  */
	 @GetMapping("/orderDetail")
     public Result<?> orderDetail(CmOrderParam param) {
		 return cmShopGroupBuyingProductService.orderDetail(param);
	 }

	 /**
	  * 用户取消订单接口
	  */
	 // @PostMapping("/cancelOrder")
	 // public Result<?> cancelOrder(@RequestBody CmOrderParam param) throws Exception {
	// 	 return cmShopGroupBuyingProductService.cancelOrder(param);
	// 	 // return null;
	 // }

	 /**
	  * 我参与的订单
	  */
	 @GetMapping("/myOrder")
     public Result<?> myOrder() {
		 return cmShopGroupBuyingProductService.myOrder();
	 }

	 /**
	  * 查询订单状态（暂弃用）
	  */
	 /*@ApiOperation("查询订单状态")
	 @GetMapping(value = "/queryOrder")
	 public Result<?> queryOrder(@RequestParam String orderId) throws Exception {
		 return cmShopGroupBuyingProductService.queryOrder(orderId);
	 }

	 *//**
	  * 微信支付回调接口
	  *//*
	 @PostMapping("/payCallbackUrlSignUp")
	 public synchronized String payCallbackUrlSignUp(HttpServletRequest request) throws IOException {
		 return cmShopGroupBuyingProductService.wxPayCallBack(request);
	 }*/

	 /**
	  * 微信退款回调接口
	  */
	 @PostMapping("/refundCallbackUrlSignUp")
	 public Object  refundCallbackUrlSignUp(
			 @RequestBody String requestBody,
			 @RequestHeader("Wechatpay-Serial") String serial,
			 @RequestHeader("Wechatpay-Signature") String signature,
			 @RequestHeader("Wechatpay-Timestamp") String timestamp,
			 @RequestHeader("Wechatpay-Nonce") String nonce
	 ) throws IOException {
		 return cmShopGroupBuyingProductService.wxRefundCallBack(requestBody, serial, signature, timestamp, nonce);
	 }

 }
