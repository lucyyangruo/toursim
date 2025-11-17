package org.jeecg.exterior.params;

import lombok.Data;
import org.jeecg.common.util.DateUtils;

import javax.validation.constraints.NotNull;

/**
 * 线上协议签约参数
 */
@Data
public class CmProtocolSignParam {
    @NotNull(message = "请求流水号不能为空")
    private String reqTraceNum;
    @NotNull(message = "签约会员编号不能为空")
    private String signNum;
    private String memberName;
    private String agreementType;
    private String jumpPageType;
    private String jumpUrl;
    private String notifyUrl;

    public CmProtocolSignParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
