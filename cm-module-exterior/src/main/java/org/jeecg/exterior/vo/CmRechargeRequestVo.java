package org.jeecg.exterior.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 充值申请响应VO
 */
@Data
@ApiModel(description = "充值申请业务响应参数")
public class CmRechargeRequestVo {

    @ApiModelProperty(value = "扩展参数", required = false, notes = "长度限制200字符", position = 1)
    private String extendParams;
    @ApiModelProperty(value = "支付金额", required = false, notes = "长度限制200字符", position = 1)
    private Long payAmount;

    @ApiModelProperty(value = "交易日期", required = false, notes = "长度限制200字符", position = 1)
    private String transDate;

    @ApiModelProperty(value = "通联订单号", required = true, notes = "长度限制40字符", position = 2)
    private String respTraceNum;

    @ApiModelProperty(value = "商户订单号", required = true, notes = "长度限制50字符", position = 3)
    private String reqTraceNum;

    @ApiModelProperty(value = "订单状态", required = false, notes = "长度限制1字符，仅交易验证方式为“0”时返回。订单成功时会发订单结果通知商户", position = 4)
    private String result;

    @ApiModelProperty(value = "渠道参数信息（支付详情）", required = false, notes = "JSON格式字符串，渠道返回时有值", position = 5)
    private String channelParamInfo;

    @ApiModelProperty(value = "渠道参数信息（前端支付参数）", required = false,
            notes = "JSON格式字符串，渠道返回时有值。包含：1.扫码支付信息/JS支付串信息（微信、支付宝、QQ钱包）；2.交易验证方式（收银宝快捷）；3.收银宝小程序收银台支付参数（innappid）；4.收银宝手机安全控件支付参数（innappid）",
            position = 6)
    private String chnlFrontParamInfo;

    @ApiModelProperty(value = "业务返回码", required = true, notes = "长度限制5字符。00000：成功；66666、66667：处理中；其他：失败", position = 7)
    private String respCode;

    @ApiModelProperty(value = "业务返回说明", required = true, notes = "长度限制200字符", position = 8)
    private String respMsg;

    @ApiModelProperty(value = "是否微信订单预消费", required = false, notes = "长度限制40字符，枚举值：0-否，1-是。仅订单子支付模式为微信订单预消费时返回", position = 9)
    private String isPreConsume;
}