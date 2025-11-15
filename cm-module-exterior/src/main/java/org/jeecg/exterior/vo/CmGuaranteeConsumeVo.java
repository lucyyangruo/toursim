package org.jeecg.exterior.vo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 担保消费vo
 */
@Data
public class CmGuaranteeConsumeVo {
    //支付金额
    private String payAmount;
    //通联订单号
    private String respTraceNum;
    //商户订单号
    private String reqTraceNum;
    //订单状态
    private String result;
    //订单金额
    private String orderAmount;
    //渠道参数信息（前端支付参数）
    private String chnlFrontParamInfo;
    private String transDate;
    private String respCode;
    private String respMsg;
}
