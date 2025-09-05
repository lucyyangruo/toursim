package org.jeecg.shop.utils;

import com.github.binarywang.wxpay.exception.WxPayException;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.service.WxPayService;
import com.wechat.pay.java.core.util.PemUtil;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.IpUtils;
import org.jeecg.common.util.RestUtil;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.shop.config.WxPayProperties;
import org.jeecg.shop.entity.CmShopApp;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.service.ICmShopAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Map;
import java.util.Random;

@Slf4j
@Component
public class PayUtils {

    private static final String SYMBOLS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final Random RANDOM = new SecureRandom();

    @Autowired
    private WxPayService wxPayService;
    @Autowired
    private WxPayUtils wxPayUtils;
    @Autowired
    private ICmShopAppService appService;
    @Autowired
    private WxPayProperties payProperties;
    // @Autowired
    // @Qualifier("merchant1PayService")
    // private JsapiServiceExtension jsapiService;

    /**
     * 微信支付
     * @return
     */
    public Object onPaymentByWechat(CmShopUser user, String tradeNo, BigDecimal onlineMoney,
                                    String paySource, Map<String, Object> result, Integer orderType,
                                    Integer multiple) throws Exception{
        CmShopApp app = appService.getById(user.getAppId());
        if(app.getWxPayKind() == 2) {
            return this.onPaymentByWechatV2(user, tradeNo, onlineMoney,
                    paySource,result,orderType,multiple);
        }else {
            return this.onPaymentByWechatV3(user, tradeNo, onlineMoney,
                    paySource);
        }

    }

    public Object onPaymentByWechatV2(CmShopUser user, String tradeNo, BigDecimal onlineMoney,
                                      String paySource, Map<String, Object> result, Integer orderType,
                                      Integer multiple) throws Exception{
        WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
        request.setBody(tradeNo);
        request.setOutTradeNo(tradeNo);
        request.setTotalFee(onlineMoney.multiply(new BigDecimal(100)).intValue());
        //获取request
        HttpServletRequest httpRequest = SpringContextUtils.getHttpServletRequest();
        request.setSpbillCreateIp(IpUtils.getIpAddr(httpRequest));
        String baseUrl = RestUtil.getBaseUrl();
        request.setNotifyUrl(baseUrl + "/shop/orderPayment/paySuccess");
        request.setTradeType("JSAPI");
        if("mp".equals(user.getRegSource())){
            request.setOpenid(user.getMpopenId());
        }else if("wx".equals(user.getRegSource())){
            request.setOpenid(user.getOpenId());
        }
        if("h5".equals(paySource)){
            request.setTradeType("MWEB");
            //场景信息 必要参数
            JSONObject sceneInfo = new JSONObject();
            sceneInfo.put("type", "Wap");
            sceneInfo.put("wap_url", IpUtils.getServerIp());
            sceneInfo.put("wap_name", "支付");
            request.setSceneInfo(sceneInfo.toJSONString());
            request.setOpenid("");
            result.put("returnUrl", URLEncoder.encode(IpUtils.getServerIp() + "/h5/pages/order/myorder", "UTF-8"));
        }
        JSONObject attach = new JSONObject();
        attach.put("orderType", orderType);
        attach.put("paySource", paySource);
        attach.put("multiple", multiple);
        request.setAttach(attach.toJSONString());
        // 先设置，再调用
        this.wxPayService.switchover(wxPayUtils.getConfig(wxPayService, paySource, user.getAppId()));
        return this.wxPayService.createOrder(request);
    }


    public Object onPaymentByWechatV3(CmShopUser user, String tradeNo, BigDecimal onlineMoney,
                                      String paySource) throws Exception{
        WxPayUnifiedOrderV3Request request = new WxPayUnifiedOrderV3Request();
        request.setOutTradeNo(tradeNo);
        WxPayUnifiedOrderV3Request.Amount am = new WxPayUnifiedOrderV3Request.Amount();
        am.setTotal(onlineMoney.multiply(new BigDecimal(100)).intValue());
        am.setCurrency("CNY");
        request.setAmount(am);
        HttpServletRequest httpRequest = SpringContextUtils.getHttpServletRequest();
        request.setNotifyUrl(IpUtils.getServerIp() + "/shop/orderPayment/paySuccess");
        request.setDescription(tradeNo);

        WxPayUnifiedOrderV3Request.SceneInfo scen = new WxPayUnifiedOrderV3Request.SceneInfo();
        scen.setPayerClientIp(IpUtils.getIpAddr(httpRequest));

        TradeTypeEnum tradeTypeEnum = null;
        WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
        payer.setOpenid(user.getOpenId());
        tradeTypeEnum = TradeTypeEnum.JSAPI;
        request.setSceneInfo(scen);
        request.setPayer(payer);
        JSONObject attach = new JSONObject();
        attach.put("orderType", OrderTypeEnum.MASTER.getValue());
        attach.put("paySource", paySource);
        request.setAttach(attach.toJSONString());
        // 先设置，再调用
        this.wxPayService.switchover(wxPayUtils.getConfig(wxPayService, paySource, null));
        return this.wxPayService.createOrderV3(tradeTypeEnum, request);
    }

    /**
     * 支付宝支付
     * @return
     */
    public Object onPaymentByAlipay(CmShopUser user, String tradeNo, BigDecimal onlineMoney,
                                     String paySource, Integer orderType, int multiple) throws Exception{
        CmShopApp app = appService.getById(user.getAppId());
        AlipayClient alipayClient = new DefaultAlipayClient(
                "https://openapi.alipay.com/gateway.do",
                app.getAlipayAppid(), app.getAlipayPrivatekey(),"json","UTF-8",
                app.getAlipayPublickey(),"RSA2");
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        request.setNotifyUrl(IpUtils.getServerIp()+ "/api/job/notify/alipayNotify?orderType="+orderType
                +"&paySource="+paySource+"&ple="+multiple);
        request.setReturnUrl(IpUtils.getServerIp() + "/api/job/notify/alipayReturn?orderType="+orderType
                +"&paySource="+paySource+"&ple="+multiple);
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", tradeNo);
        bizContent.put("total_amount", onlineMoney);
        bizContent.put("subject", "订单支付");
        bizContent.put("product_code", "QUICK_WAP_WAY");
        request.setBizContent(bizContent.toString());
        AlipayTradeWapPayResponse response = alipayClient.pageExecute(request);
        if(response.isSuccess()){
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
        }
        return response.getBody();
    }

    /**
     * 获取请求头签名
     */
    public static SignatureHeader getSignatureHeader(HttpServletRequest request) {
        SignatureHeader signatureHeader = new SignatureHeader();
        signatureHeader.setSignature(request.getHeader("Wechatpay-Signature"));
        signatureHeader.setNonce(request.getHeader("Wechatpay-Nonce"));
        signatureHeader.setSerial(request.getHeader("Wechatpay-Serial"));
        signatureHeader.setTimeStamp(request.getHeader("Wechatpay-TimeStamp"));
        return signatureHeader;
    }

    public static String getSign(String signatureStr,String privateKey) throws InvalidKeyException, NoSuchAlgorithmException, SignatureException, IOException, URISyntaxException {
        //replace 根据实际情况，不一定都需要
        String replace = privateKey.replace("\\n", "\n");
        PrivateKey merchantPrivateKey = PemUtil.loadPrivateKeyFromPath(replace);
        Signature sign = Signature.getInstance("SHA256withRSA");
        sign.initSign(merchantPrivateKey);
        sign.update(signatureStr.getBytes(StandardCharsets.UTF_8));
        return Base64Utils.encodeToString(sign.sign());
    }

    /**
     * 获取随机字符串 Nonce Str
     *
     * @return String 随机字符串
     */
    public static String generateNonceStr() {
        char[] nonceChars = new char[32];
        for (int index = 0; index < nonceChars.length; ++index) {
            nonceChars[index] = SYMBOLS.charAt(RANDOM.nextInt(SYMBOLS.length()));
        }
        return new String(nonceChars);
    }

    /**
     * 获取请求体
     *
     */
    public static String getRequestBody(HttpServletRequest request) throws IOException {
        ServletInputStream stream = null;
        BufferedReader reader = null;
        StringBuffer sb = new StringBuffer();
        try {
            stream = request.getInputStream();
            // 获取响应
            reader = new BufferedReader(new InputStreamReader(stream));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            throw new IOException("读取返回支付接口数据流出现异常！");
        } finally {
            reader.close();
        }
        return sb.toString();
    }

    /**
     * 查询支付订单信息
     */
    // public Transaction queryOrderInfo(String outTradeNo, String transactionId) {
    //     if (StrUtil.isNotBlank(outTradeNo)) {
    //         // 根据商户订单号查询订单
    //         QueryOrderByOutTradeNoRequest queryRequest = new QueryOrderByOutTradeNoRequest();
    //         queryRequest.setMchid(payProperties.getMchId());
    //         queryRequest.setOutTradeNo(outTradeNo);
    //         return jsapiService.queryOrderByOutTradeNo(queryRequest);
    //     } else if (StrUtil.isNotBlank(transactionId)) {
    //         // 根据微信订单号查询订单
    //         QueryOrderByIdRequest queryRequest = new QueryOrderByIdRequest();
    //         queryRequest.setMchid(payProperties.getMchId());
    //         queryRequest.setTransactionId(transactionId);
    //         return jsapiService.queryOrderById(queryRequest);
    //     } else {
    //         throw new JeecgBootException("订单查询失败，商户订单号和微信订单号不能同时为空");
    //     }
    // }

    /**
     * 关闭订单
     */
    // public void closeOrder(String outTradeNo)  {
    //     CloseOrderRequest closeRequest = new CloseOrderRequest();
    //     closeRequest.setMchid(payProperties.getMchId());
    //     closeRequest.setOutTradeNo(outTradeNo);
    //     // 方法没有返回值，意味着成功时API返回204 No Content
    //     jsapiService.closeOrder(closeRequest);
    // }

}
