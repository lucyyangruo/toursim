package org.jeecg.exterior.vo;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * 退款申请vo
 */
@Data
public class CmRefundRequestVo {
    //订单状态
    private String result;
    //商户订单号
    private String reqTraceNum;
    //通联订单号
    private String respTraceNum;
    //扩展信息
    private String extendParams;
    //渠道参数信息
    private JSONObject channelParamInfo;
    private String respCode;
    private String respMsg;
}
