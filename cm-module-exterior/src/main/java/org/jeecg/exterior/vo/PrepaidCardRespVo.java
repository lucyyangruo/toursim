package org.jeecg.exterior.vo;

import lombok.Data;

/**
 * 储值卡订单核销响应参数
 * 对应接口：transCode=2094
 */
@Data
public class PrepaidCardRespVo {
    /**
     * 订单状态
     * 长度1，非必填
     */
    private String result;
    /**
     * 商户订单号
     * 长度50，必填（与请求参数中的reqTraceNum对应）
     */
    private String reqTraceNum;
    /**
     * 通联订单号
     * 长度40，必填（通联系统生成的订单标识）
     */
    private String respTraceNum;
    /**
     * 扩展参数
     * 长度200，非必填
     */
    private String extendParams;
    /**
     * 业务返回码
     * 长度5，必填（标识业务处理结果，例如：00000表示成功）
     */
    private String respCode;
    /**
     * 业务返回说明
     * 长度200，必填（对返回码的文字说明）
     */
    private String respMsg;
}