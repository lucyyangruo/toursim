package org.jeecg.b2b.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_b2b_payment")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "B2B支付记录", description = "V1人工确认收款，预留第三方对接字段")
public class CmB2bPayment implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "关联门店订单ID")
    private String storeOrderId;

    @ApiModelProperty(value = "付款门店ID")
    private String storeId;

    @ApiModelProperty(value = "应付金额")
    private BigDecimal paymentAmount;

    @ApiModelProperty(value = "实际支付金额（确认后填写）")
    private BigDecimal actualAmount;

    @ApiModelProperty(value = "平台内部交易号")
    private String tradeNo;

    @ApiModelProperty(value = "支付方式：OFFLINE/WECHAT/ALIPAY/TONGLIAN")
    private String paymentMethod;

    @ApiModelProperty(value = "支付状态 0=待支付 1=支付成功 2=支付失败 3=已退款")
    private Integer paymentStatus;

    @ApiModelProperty(value = "【待接入】第三方平台交易号")
    private String thirdTradeNo;

    @ApiModelProperty(value = "【待接入】第三方回调原始数据（JSON）")
    private String callbackData;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "【待接入】支付码过期时间")
    private Date expireTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "支付成功时间")
    private Date paidTime;

    @ApiModelProperty(value = "V1人工确认人")
    private String confirmBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "退款时间")
    private Date refundTime;

    @ApiModelProperty(value = "退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "修改人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
}
