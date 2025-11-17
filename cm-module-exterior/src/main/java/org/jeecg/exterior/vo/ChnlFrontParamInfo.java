package org.jeecg.exterior.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 渠道参数信息（前端支付参数）VO
 * 用于封装前端支付所需的各类渠道参数信息
 */
@Data
@ApiModel(value = "ChnlFrontParamVO", description = "渠道参数信息（前端支付参数）")
public class ChnlFrontParamInfo {

    @ApiModelProperty(value = "扫码支付信息/JS支付串信息", 
                      notes = "1、扫码支付(正扫)必传: 微信、支付宝的支付串，供转化为二维码；\n" +
                              "2、JS支付必传: 微信公众号JS支付返回json字符串，支付宝JS支付返回交易单号，QQ钱包JS支付返回支付链接；\n" +
                              "3、收银宝微信小程序支付参数/微信原生小程序支付参数必传（有效时间60分钟）；\n" +
                              "4、微信原生H5支付参数返回mweb_url支付跳转链接（有效期5分钟）；\n" +
                              "5、支付宝原生APP支付参数必传，用于调用支付宝SDK唤起支付",
                      required = false)
    private String chnlPayInfo;

    @ApiModelProperty(value = "交易验证方式（收银宝快捷）", 
                      notes = "当模式为“收银宝快捷”且需验证短信验证码时才返回；返回值为“1”表示需继续调用【确认支付（后台+短信验证码确认）】",
                      required = false)
    private Long verifyType;

    @ApiModelProperty(value = "小程序收银台支付参数", 
                      notes = "微信小程序收银台、支付宝小程序收银宝支付返回；调用时需遍历原样上送，不能缺字段，否则会造成签名失败等问题",
                      required = false)
    private String appletPayParams;

    @ApiModelProperty(value = "微企付支付前端跳转信息", 
                      required = false)
    private String WQFChnlFrontParamInfo;

    @ApiModelProperty(value = "微信B2b小程序门店助手支付前端跳转信息", 
                      required = false)
    private String B2bChannelParamInfo;

    @ApiModelProperty(value = "银行汇入金打款信息", 
                      required = false)
    private String bankFundInParamInfo;

    @ApiModelProperty(value = "云商通收银台支付链接", 
                      notes = "仅支付模式为云商通收银台（CASHIER_YST）时返回",
                      required = false)
    private String ystCashierUrl;

    @ApiModelProperty(value = "收付通汇入金打款信息", 
                      notes = "支付模式为收付通汇入金时返回",
                      required = false)
    private String SFTFundInParamInfo;
}