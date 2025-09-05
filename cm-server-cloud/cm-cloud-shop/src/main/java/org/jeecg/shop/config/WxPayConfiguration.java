package org.jeecg.shop.config;

import com.github.binarywang.wxpay.service.WxPayService;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.refund.RefundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.ClassPathResource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

// @Configuration
// @ConditionalOnClass({WxPayService.class, WxPayProperties.class})
public class WxPayConfiguration {

    // @Autowired
    // private WxPayProperties properties;
    private final WxPayProperties properties = new WxPayProperties();

    // 商户1的配置属性
    // @Bean("merchant1Properties")
    // @ConfigurationProperties(prefix = "wx.pay.merchant1")
    // public WxPayProperties merchant1Properties() {
    //     return new WxPayProperties();
    // }

    // 商户2的配置属性
    // @Bean("merchant2Properties")
    // @ConfigurationProperties(prefix = "wx.pay.merchant2")
    // public WxPayProperties merchant2Properties() {
    //     return new WxPayProperties();
    // }

    // 商户1的支付服务
    @Bean("merchant1PayService")
    public JsapiServiceExtension merchant1PayService() throws IOException {
        return buildWxPayService();
    }

    // 商户2的支付服务
    // @Bean("merchant2PayService")
    // public JsapiServiceExtension merchant2PayService(@Qualifier("merchant2Properties") WxPayProperties properties) throws IOException {
    //     return buildWxPayService(properties);
    // }

    // 商户1的退款服务
    @Bean("refundService1")
    public RefundService refund1Service() {
         return buildWxRefundService();
    }

    /**
     * 公共配置构建逻辑
     */
    private JsapiServiceExtension buildWxPayService() throws IOException {

        ClassPathResource keyClassPath = new ClassPathResource("/wx/apiclient_key.pem");//获取到resources路径下面的文件信息，包含了文件的path
        byte[] keyBytes;

        try (InputStream in = keyClassPath.getInputStream()) {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[1024];
            int byteRead;
            while ((byteRead = in.read(data)) != -1) {
                buffer.write(data, 0, byteRead);
            }
            keyBytes = buffer.toByteArray();
        }
        String privateKey = new String(keyBytes, StandardCharsets.UTF_8);
        Config config = new RSAAutoCertificateConfig.Builder()
                .merchantId(properties.getMchId())
                .merchantSerialNumber(properties.getMchSerialNo())
                .apiV3Key(properties.getApiKey())
                .privateKey(privateKey)
                .build();

        // 构建service
        // return new JsapiService.Builder().config(config).build();
        return new JsapiServiceExtension.Builder().config(config).build();
    }

    /**
     * 退款服务
     */
    private RefundService buildWxRefundService() {

        Config config =
                new RSAAutoCertificateConfig.Builder()
                        .merchantId(properties.getMchId())
                        .privateKeyFromPath(properties.getKeyPath())
                        .merchantSerialNumber(properties.getMchSerialNo())
                        .apiV3Key(properties.getApiKey())
                        .build();
        // 构建service
        return new RefundService.Builder().config(config).build();
    }

    /*// 商户1的支付服务
    @Bean("merchant1PayService")
    public WxPayService merchant1PayService(@Qualifier("merchant1Properties") WxPayProperties properties) {
        return buildWxPayService(properties);
    }

    // 商户2的支付服务
    @Bean("merchant2PayService")
    public WxPayService merchant2PayService(@Qualifier("merchant2Properties") WxPayProperties properties) {
        return buildWxPayService(properties);
    }*/

    // 公共配置构建逻辑
    /*private WxPayService buildWxPayService(WxPayProperties properties) {
        WxPayConfig payConfig = new WxPayConfig();
        payConfig.setMchId(properties.getMchId());
        payConfig.setAppId(properties.getAppId());
        payConfig.setCertSerialNo(properties.getCertSerialNo());
        payConfig.setPrivateKeyPath(properties.getPrivateKeyPath());
        payConfig.setPrivateCertPath(properties.getPrivateCertPath());
        payConfig.setApiV3Key(properties.getApiV3Key());
        payConfig.setNotifyUrl(properties.getNotifyUrl());

        WxPayServiceImpl wxPayService = new WxPayServiceImpl();
        wxPayService.setConfig(payConfig);
        return wxPayService;
    }*/
}
