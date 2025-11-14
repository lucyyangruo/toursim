package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 确认绑定/解绑手机号
 */
@Data
public class CmConfirmPhoneBindingVo {
    //响应流水号
    private String respTraceNum;
    //绑定或解绑手机号
    private String phone;
    private String respCode;
    private String respMsg;
}
