package org.jeecg.exterior.params;

import lombok.Data;
import org.jeecg.common.util.DateUtils;

import javax.validation.constraints.NotNull;

/**
 * 确认绑定/解绑手机号
 */
@Data
public class CmConfirmPhoneBindingParam {
    private String reqTraceNum;
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
    @NotNull(message = "申请响应业务关联流水号不能为空")
    private String applyRespTraceNum;
    @NotNull(message = "绑定或解绑手机不能为空")
    private String phone;
    @NotNull(message = "短信验证码不能为空")
    private String verifyCode;

    public CmConfirmPhoneBindingParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
