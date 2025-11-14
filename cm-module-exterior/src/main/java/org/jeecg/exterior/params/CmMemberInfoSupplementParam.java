package org.jeecg.exterior.params;

import lombok.Data;
import org.jeecg.common.util.DateUtils;

import javax.validation.constraints.NotNull;

/**
 * 会员资料补录参数
 */
@Data
public class CmMemberInfoSupplementParam {
    //商户会员编号
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
    //请求流水号
    @NotNull(message = "请求流水号不能为空")
    private String reqTraceNum;
    //会员资料补录结果异步通知地址
    @NotNull(message = "会员资料补录结果异步通知地址不能为空")
    private String notifyUrl;
    //法人身份证（肖像面）
    private String legpCerFront;
    //法人身份证（国徽面）
    private String legpCerBack;
    //统一信用证
    private String unifiedSocialCredit;
    //其他影印件类型
    private String otherPhotocopyType;
    //影印件图片文件
    private String photocopyToken;

    public CmMemberInfoSupplementParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}
