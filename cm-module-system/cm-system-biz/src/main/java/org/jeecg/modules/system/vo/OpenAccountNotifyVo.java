package org.jeecg.modules.system.vo;

import lombok.Data;
import org.jeecg.common.util.DateUtils;

@Data
public class OpenAccountNotifyVo {
    //商户请求流水
    private String reqTraceNum;
    //商户会员编号
    private String signNum;
    //审核结果
    private String auditResult;
    //审核时间
    private String auditTime;
    //人工审核备注
    private String remark;
    //失败原因
    private String auditResultMsg;

    public OpenAccountNotifyVo() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
