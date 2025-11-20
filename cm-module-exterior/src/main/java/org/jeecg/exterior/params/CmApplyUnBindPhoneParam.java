package org.jeecg.exterior.params;

import lombok.Data;
import org.jeecg.common.util.DateUtils;
import javax.validation.constraints.NotNull;

/**
 * 会员解绑手机号申请参数
 */
@Data
public class CmApplyUnBindPhoneParam {
    private String reqTraceNum;
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
    @NotNull(message = "原手机号码不能为空")
    private String oriPhone;

    public CmApplyUnBindPhoneParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
