package org.jeecg.exterior.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "payment")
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
}
