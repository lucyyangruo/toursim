package org.jeecg.exterior.vo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import java.util.List;

/**
 * 会员信息查询vo
 */
@Data
public class CmMemberInfoVo {
    private String id;
    private String respCode;
    private String respMsg;
    //商户会员编号
    private String signNum;
    //会员基本信息
    private List<JSONObject> memberBasicInfo;
    //协议信息
    private List<JSONObject> agreementArray;
    //影印件OCR核对结果
    private JSONObject ocrResultJson;
    //绑定手机号信息
    private JSONObject bindPhoneJson;
    //支付账户开户信息
    private JSONObject payAcctOpenJson;
    //支付账户审核结果详情
    private JSONObject payAcctAuditJson;
    //银行子账户信息
    private JSONObject bankSubAcctInfo;
    //待结算户信息
    private JSONObject settleAcctInfo;
    //会员交易控制类型
    private JSONObject memberControlInfo;
}
