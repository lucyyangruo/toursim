package org.jeecg.common.system.vo;

import lombok.Data;

@Data
public class ChannelParamInfoVO {
        // 卡类型：00-借记卡，02-信用卡，99-其他（花呗/余额等）
        private String acctType;
        // 发卡行：对应收银宝接口的bankcode字段，标识付款银行卡的发卡银行编码
        private String bankCode;
        // 渠道实际交易金额：支付渠道实际发生的交易金额，单位为分
        private String chnlAmount;
        // 渠道手续费：支付渠道收取的交易手续费，单位为分
        private String chnlFee;
        // 渠道完成时间：支付渠道交易完成的时间，收银宝POS支付时必填（取值为收银宝接口paytime字段）
        private String chnlFinTime;
        // 渠道商户号：支付渠道分配的商户号（如收银宝商户号）
        private String chnlMchtNo;
        // 收银宝交易单号：收银宝渠道生成的交易流水号
        private String chnlTradeCode;
        // 交易类型：收银宝渠道返回的交易类型（对应收银宝接口trxcode字段）；退款订单透传退款落地的渠道交易类型
        private String chnlTransCode;
        // 后侧渠道流水号：第三方支付平台的交易单号（如支付宝订单号、微信交易单号），用于快速定位订单
        private String chnlTrxid;
        // 渠道子商户号：仅微信/支付宝交易有效，标识渠道下的子商户编号
        private String cmId;
        // 业务流水：统一下单时对应的reqsn订单号（对应收银宝cusorderid字段）
        private String cusOrderid;
        // 结算周期：1-预收，2-日结，4-月结，8-向持卡人收
        private String feeCycle;
        // 原始下单金额：收银宝渠道记录的原始下单金额
        private String initAmt;
        // 交易账号：微信支付返回openid，支付宝返回user_id，刷卡交易返回隐藏卡号（如621700****4586，对应收银宝acct字段）
        private String payAcctNo;
        // 终端参考号：取值为收银宝接口termrefnum字段，收银宝POS支付时会有值
        private String termRefnum;
        // 终端流水号：收银宝终端生成的流水号（对应收银宝接口traceno字段）
        private String traceNo;
        // 交易金额：该字段文档未明确说明，建议结合业务场景确认（若冗余可参考chnlAmount或initAmt字段含义）
        private String trxAmt;
        // 交易请求日期：格式为yyyymmdd，标识发起交易请求的日期
        private String trxDate;
        // 交易状态（0000：成功，其他：失败）：支付渠道返回的交易结果编码，用于判断渠道侧交易是否成功
        private String trxStatus;
    }