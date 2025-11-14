package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;
import javax.validation.constraints.NotNull;

/**
 * 会员绑定手机号申请参数
 */
@Data
public class CmApplyBindPhoneParam {
    private String reqTraceNum;
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
    @NotNull(message = "绑定手机号不能为空")
    private String phone;
    @NotNull(message = "绑定手机类型不能为空")
    private String phoneType;
    private String jumpUrl;
    private String notifyUrl;
    private JSONObject authPerInfo;

    public CmApplyBindPhoneParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
