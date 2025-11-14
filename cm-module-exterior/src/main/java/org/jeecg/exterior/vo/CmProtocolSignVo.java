package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 线上协议签约vo
 */
@Data
public class CmProtocolSignVo {
    //响应流水号
    private String respTraceNum;
    //会员签订的相关协议签约地址
    private String signAgreementUrl;
    private String respCode;
    private String respMsg;
}
