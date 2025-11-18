package org.jeecg.common.system.vo;

import lombok.Data;

/**
 * 充值结果通知的业务数据实体
 * 接收充值相关的交易结果、签约信息、金额、渠道参数等核心数据
 */
@Data
public class RechargeNotifyBizVO {
    // 交易结果（1：成功，其他：失败）
    private String result;
    // 签约编号：用户与平台签订的充值相关签约协议编号
    private String signNum;
    // 完成时间：充值交易最终完成的时间（格式遵循业务约定）
    private String finishTime;
    // 订单金额：充值订单的总金额，单位为分
    private String orderAmount;
    // 响应跟踪号：平台返回的交易响应跟踪标识，用于日志排查和流程追溯
    private String respTraceNum;
    // 平台账户类型：接收充值的平台账户类型（如普通账户、专用账户等，具体值由业务定义）
    private String platAcctType;
    // 请求跟踪号：发起充值请求时的唯一跟踪标识，与respTraceNum配套用于链路追踪
    private String reqTraceNum;
    // 渠道参数信息：充值所使用支付渠道的详细交易参数（如收银宝、微信、支付宝等渠道的具体信息）
    private String channelParamInfo;
    // 接收方签约编号：充值资金接收方的签约协议编号（若涉及多方签约场景）
    private String receiverSignNum;
    //渠道参数信息对象
    private ChannelParamInfoVO channelInfo;
}