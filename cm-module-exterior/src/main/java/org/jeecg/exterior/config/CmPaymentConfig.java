package org.jeecg.exterior.config;

import lombok.Data;

@Data
public class CmPaymentConfig {
    private String allinpayPublicKeyStr;
    private String url;
    private String memberUrl;
    private String queryUrl;
    private String spAppId;
    private String appId;
    private String secretKey;
    private String fileDownloadUrl;
    private String format;
    private String charset;
    private String signType;
    private String version;
    private String notifyUrl;
    private String privateKeyStr;
    private String fileUploadUrl;
    //企业开户通知接口
    private String openAccountCallbackUrl;
    //签约协议回显接口
    private String protocolSignCallbackUrl;
    //签约协议前台跳转地址
    private String protocolSignJumpUrl;
    //资料补录通知接口
    private String memberInfoSupplementCallbackUrl;
}
