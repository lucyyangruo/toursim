package org.jeecg.exterior.response;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.io.Serializable;

/**
 * 请求对象
 */
@Data
public class CmTxRequest implements Serializable {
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
    private String bizData;

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
