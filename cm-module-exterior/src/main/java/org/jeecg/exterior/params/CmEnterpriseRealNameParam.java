package org.jeecg.exterior.params;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import lombok.Data;
import org.jeecg.common.util.DateUtils;


/**
 * 企业会员实名开户
 */
@Data
public class CmEnterpriseRealNameParam {
    //商户请求流水号
    @NotNull(message = "商户请求流水号不能为空")
    private String reqTraceNum;
    //商户会员编号
    @NotNull(message = "商户会员编号不能为空")
    private String signNum;
    //会员角色
    private String memberRole;
    //企业会员审核结果通知地址
    @NotNull(message = "企业会员审核结果通知地址不能为空")
    private String notifyUrl;
    //企业基本信息
    @Valid
    @NotNull(message = "企业基本信息不能为空")
    private CmEnterpriseBaseInfoParam enterpriseBaseInfo;
    //银行账户信息
    @Valid
    @NotNull(message = "银行账户信息不能为空")
    private CmBankAcctDetailParam bankAcctDetail;

    public CmEnterpriseRealNameParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }

}
