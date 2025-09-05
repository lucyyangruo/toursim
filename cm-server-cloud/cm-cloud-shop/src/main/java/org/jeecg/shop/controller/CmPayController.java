package org.jeecg.shop.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.AesUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmLiveOrders;
import org.jeecg.shop.entity.CmShopApp;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.enums.OrderPayStatusEnum;
import org.jeecg.shop.enums.OrderPayTypeEnum;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.service.ICmLiveOrdersService;
import org.jeecg.shop.service.ICmShopAppService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.utils.WxPayUtils;
import org.jeecg.shop.vo.OrderPayVo;
import org.jeecg.shop.vo.PayDataVo;
import org.jeecg.shop.vo.PlaceOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单支付
 * @author hanbin
 * @date 2024/9/19 14:18
 */
@Api(tags="订单支付")
@RestController
@RequestMapping("/shop/orderPayment")
@Slf4j
public class CmPayController extends JeecgController<CmLiveOrders, ICmLiveOrdersService> {
   @Autowired
   private ICmLiveOrdersService cmLiveOrdersService;
   @Autowired
   private ICmShopUserService cmShopUserService;
   @Autowired
   private ICmShopAppService cmShopAppService;
   @Autowired
   private WxPayService wxPayService;
   @Autowired
   private WxPayUtils wxPayUtils;

   /**
       *
       * @param orderId  订单id
       * @param paySource 支付来源（微信、H5）
       * @return Result<Map<String,Object>>
       * @author hanbin
       * @date 2024/9/19 14:20
       */
      @ApiOperation(value="去支付", notes="去支付-查询")
      @GetMapping(value = "/toPay")
      public Result<Map<String, Object>> toPay(String orderId, String paySource) {
         LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
         CmShopUser user = cmShopUserService.getById(sysUser.getId());
         Map<String, Object> result = new HashMap<>();
         QueryWrapper<CmLiveOrders> queryWrapper = new QueryWrapper<CmLiveOrders>();
         queryWrapper.eq("id", orderId).eq("user_id", sysUser.getId());
         CmLiveOrders order = cmLiveOrdersService.getOne(queryWrapper);
         result.put("payPrice", order.getRealPayAmount());
         result.put("balance", user.getBalance());
         // 开启的支付类型
         result.put("payTypes", cmShopAppService.getPayType(paySource));
         return Result.ok(result);
   }

   @ApiOperation(value="支付", notes="支付操作")
   @PostMapping(value = "/pay")
   public Result<Map<String, Object>> pay(@RequestBody OrderPayVo orderPayVo) {
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
      Map<String, Object> map = cmLiveOrdersService.orderPay(orderPayVo, sysUser);
      // 订单类型
      map.put("orderType", OrderTypeEnum.MASTER.getValue());
      return Result.ok(map);
   }

   /**
    * 支付成功回调
    * @return Result<Map<String,Object>>
    * @author hanbin
    * @date 2024/9/27 10:16
    */
   @ApiOperation(value="支付成功回调", notes="支付成功回调")
   @PostMapping(value = "/paySuccess")
   public String paySuccess(HttpServletRequest request) {
      String wechatpaySerial = request.getHeader("wechatpay-serial");
      if(StringUtils.hasText(wechatpaySerial)){
         CmShopApp app = cmShopAppService.getOne(new LambdaQueryWrapper<CmShopApp>()
                 .eq(CmShopApp::getWechatpaySerial, wechatpaySerial));
         return this.wxPayV3(request, app);
      }else{
         return this.wxPayV2(request);
      }
   }

   public String wxPayV2(HttpServletRequest request) {
      try {
         log.info("微信支付回调");
         String xmlResult = IOUtils.toString(request.getInputStream(), request.getCharacterEncoding());
         log.info("xmlResult"+ xmlResult);
         // 未验签，仅取值
         WxPayOrderNotifyResult preResult = WxPayOrderNotifyResult.fromXML(xmlResult);
         // 附加字段
         JSONObject attach = JSON.parseObject(preResult.getAttach());
         LambdaQueryWrapper<CmLiveOrders> wrapper = new LambdaQueryWrapper<>();
         wrapper.eq(CmLiveOrders::getTradingOrderNo, preResult.getOutTradeNo());
         CmLiveOrders order = cmLiveOrdersService.getOne(wrapper);
         if(OrderPayStatusEnum.LIVE_PAY_STATUS_YZF.getStatus().equals(order.getPayStatus())){
            return WxPayNotifyResponse.success("处理成功!");
         }
         LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
         CmShopUser shopUser = cmShopUserService.getById(sysUser.getId());
         // 验签结果
         WxPayOrderNotifyResult result = wxPayService.switchoverTo(wxPayUtils.getConfig(wxPayService, attach.getString("paySource"), shopUser.getAppId())).parseOrderNotifyResult(xmlResult);
         // 处理支付回调
         PayDataVo payDataVo = new PayDataVo();
         payDataVo.setTransaction_id(result.getTransactionId());
         payDataVo.setAttach(attach);
         cmLiveOrdersService.onPaySuccess(result.getOutTradeNo(), OrderPayStatusEnum.LIVE_PAY_STATUS_DZF.getStatus(), OrderPayTypeEnum.WECHAT.getValue(), payDataVo);
         return WxPayNotifyResponse.success("处理成功!");
      } catch (Exception e) {
         log.error("微信回调结果异常,异常原因:", e);
         return WxPayNotifyResponse.fail(e.getMessage());
      }
   }

   public String wxPayV3(HttpServletRequest request, CmShopApp app) {
      try {
         log.info("微信支付回调");
         Enumeration<String> headerNames = request.getHeaderNames();
         while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            // 打印Header参数的名称和值
            log.info("Header Name: " + headerName + ", Value: " + headerValue);
         }
         // 先解密
         String xmlResult = IOUtils.toString(request.getInputStream(), request.getCharacterEncoding());
         JSONObject jsonData = JSONObject.parseObject(xmlResult);
         String decryptData = AesUtils.decryptToString(jsonData.getJSONObject("resource").getString("associated_data"),
                 jsonData.getJSONObject("resource").getString("nonce"),
                 jsonData.getJSONObject("resource").getString("ciphertext"),
                 app.getApikey());
         log.info("decryptData"+ decryptData);
         JSONObject decryptJson = JSONObject.parseObject(decryptData);

         // 附加字段
         JSONObject attach = decryptJson.getJSONObject("attach");
         LambdaQueryWrapper<CmLiveOrders> wrapper = new LambdaQueryWrapper<>();
         wrapper.eq(CmLiveOrders::getTradingOrderNo, decryptJson.getString("out_trade_no"));
         CmLiveOrders order = cmLiveOrdersService.getOne(wrapper);
         if(OrderPayStatusEnum.LIVE_PAY_STATUS_YZF.getStatus().equals(order.getPayStatus())){
            return WxPayNotifyResponse.success("处理成功!");
         }
         // 处理支付回调
         PayDataVo payDataVo = new PayDataVo();
         payDataVo.setTransaction_id(decryptJson.getString("transaction_id"));
         payDataVo.setAttach(attach);
         cmLiveOrdersService.onPaySuccess(decryptJson.getString("out_trade_no"), OrderPayStatusEnum.LIVE_PAY_STATUS_DZF.getStatus(), OrderPayTypeEnum.WECHAT.getValue(), payDataVo);
         return WxPayNotifyResponse.success("处理成功!");
      } catch (Exception e) {
         log.error("微信回调结果异常,异常原因:", e);
         return WxPayNotifyResponse.fail(e.getMessage());
      }
   }
}
