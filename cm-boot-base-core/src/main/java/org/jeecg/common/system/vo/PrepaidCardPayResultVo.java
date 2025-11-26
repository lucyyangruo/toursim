package org.jeecg.common.system.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 储值卡核销解析VO
 * 用于接收bizData的JSON数据结构
 * @date 2025-11-24
 */
@Data
public class PrepaidCardPayResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 交易结果状态码 1-成功 0-失败（具体以接口文档为准）
     */
    private String result;

    /**
     * 用户标识
     */
    private String signNum;

    /**
     * 交易完成时间，格式：yyyy-MM-dd HH:mm:ss
     */
    private String finishTime;

    /**
     * 交易订单金额（单位：分）
     */
    private String orderAmount;

    /**
     * 响应跟踪号/第三方交易流水号
     */
    private String respTraceNum;

    /**
     * 请求跟踪号/商户订单号（前缀wxl通常关联微信支付）
     */
    private String reqTraceNum;
}