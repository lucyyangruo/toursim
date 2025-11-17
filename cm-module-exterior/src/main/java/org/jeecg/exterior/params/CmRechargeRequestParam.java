package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;

/**
 * 充值申请参数
 */
@Data
public class CmRechargeRequestParam {
    // 充值会员编号：商户系统用户唯一标识
    private String receiverSignNum;
    // 账户类型(00=支付账户；01=簿记账户；09=应用储值卡账户（非账后结算）；10=储值卡待结算户（账后结算）)
    private String platAcctType;
    // 商户订单号
    private String reqTraceNum;
    // 后台通知地址：支付结果异步通知回调地址，长度≤256，必填
    private String respUrl;
    // 付款人会员编号：商户系统用户唯一标识
    private String signNum;
    // 订单金额：单位分，订单金额=支付金额+营销金额（商委充值场景下=支付金额）
    private Long orderAmount;
    // 支付金额：单位分，渠道实际需支付的金额
    private Long payAmount;
    // 营销金额：单位分，平台承担的营销补贴金额
    private Long promotionAmount;
    // 抽佣金额：单位分，平台抽佣金额
    private Long couponAmount;
    // 是否处理渠道手续费：仅对"账户类型=09（应用储值卡账户）"有效
    // 取值：0=不处理（默认）；1=处理（手续费从应用储值卡账户下账至平台簿记账户）
    private String isHandleChannelFee;
    // 前台通知地址：支付完成后前端跳转地址，长度≤256，可选
    private String reqsUrl;
    // 商品名称：以下支付模式必填（快捷支付、H5收银台、微信/支付宝小程序收银台）
    private String goodsName;
    // 商品描述：补充说明商品信息，长度≤256
    private String goodsDesc;
    // 交易所在省市：仅智能路由时需要，2位地区码（如11=北京，31=上海）
    private String txDistrictCode;
    // 摘要：订单简要说明，长度≤100
    private String summary;
    // 扩展参数：接口原样返回，不可包含"|"特殊字符，长度≤200
    private String extendParams;
    // 支付模式配置
    private JSONObject payMode;
    // 接口地址
    private JSONObject apiUrl;
    // 订单过期时间：格式yyyy-MM-dd HH:mm:ss
    private String orderValidTime;

    public CmRechargeRequestParam() {
        this.reqTraceNum = DateUtils.genReqTraceNum();
    }
}