package org.jeecg.shop.config;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 微信支付属性配置类
 */
@Data
//@NoArgsConstructor
@Configuration
@ConfigurationProperties(prefix = "wx.pay.merchant1")
public class WxPayProperties {
    /**
     * 微信支付商户号
     */
    private String mchId;
    /**
     * 设置微信公众号或者小程序等的appid
     */
    private String appId;
    /**
     * 证书序列号
     */
    private String mchSerialNo;

    /**
     * 小程序密钥
     */
    private String appSecret;

    /**
     * api密钥
     */
    private String apiKey;

    /**
     * 回调接口地址
     */
    private String notifyUrl;

    /**
     * 证书地址
     */
    private String keyPath;
    /**
     * 退款回调地址
     */
    private String refundNotifyUrl;

}
