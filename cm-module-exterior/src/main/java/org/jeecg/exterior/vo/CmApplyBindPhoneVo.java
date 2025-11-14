package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 会员绑定手机号申请vo
 */
@Data
public class CmApplyBindPhoneVo {
    //响应流水号
    private String respTraceNum;
    //商户会员编号
    private String signNum;
    private String respCode;
    private String respMsg;
    //授权手机号签约链接（有效时间7天）
    private String signUrl;
}
