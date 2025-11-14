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
    @NotNull(message = "签约会员名称不能为空")
    private String memberName;
    @NotNull(message = "协议类型不能为空")
    private String agreementType;
    private String jumpPageType;
    @NotNull(message = "前台跳转地址不能为空")
    private String jumpUrl;
    @NotNull(message = "签约结果通知地址不能为空")
    private String notifyUrl;

    public CmProtocolSignParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
