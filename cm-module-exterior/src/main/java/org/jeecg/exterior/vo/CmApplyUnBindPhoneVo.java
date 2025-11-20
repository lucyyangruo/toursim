package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 会员解绑手机号申请vo
 */
@Data
public class CmApplyUnBindPhoneVo {
    private String respTraceNum;
    private String signNum;
    private String respCode;
    private String respMsg;
}
