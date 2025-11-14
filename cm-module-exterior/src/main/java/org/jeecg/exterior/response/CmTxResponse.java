package org.jeecg.exterior.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 响应对象
 */
@Data
public class CmTxResponse implements Serializable {
    private static final long serialVersionUID = 1;
    private String appId;
    private String spAppId;
    private String transCode;
    private String transDate;
    private String transTime;
    private String format;
    private String charset;
    private String signType;
    private String sign;
    private String version;
    private String code;
    private String msg;
    private String bizData;
}
