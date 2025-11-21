package org.jeecg.tickets.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ticket.payment")
public class PayConfig {
    private String allinpayPublicKeyStr ="MFkwEwYHKoZIzj0CAQYIKoEcz1UBgi0DQgAE/VKHBem28IXD30yuZN1QcNgGE4gzqgd/eX1ZEouUleLNfrnQJkOs7LzAag3q10uaH/e9+5JyJDx3ULfKS4QZPw==";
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