package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 企业会员实名开户vo
 */
@Data
public class CmEnterpriseMemberVo {
    //响应流水号
    private String respTraceNum;
    //商户会员编号
    private String signNum;
    private String respCode;
    private String respMsg;
}
