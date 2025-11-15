package org.jeecg.exterior.vo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 充值申请vo
 */
@Data
public class CmRechargeRequestVo {
    //扩展参数
    private String extendParams;
    private Long payAmount;
    //通联订单号
    private String respTraceNum;
    //商户订单号
    private String reqTraceNum;
    //订单状态
    private String result;
    //渠道参数信息（前端支付参数）
    private String chnlFrontParamInfo;
    private String transDate;
    private String respCode;
    private String respMsg;
}
