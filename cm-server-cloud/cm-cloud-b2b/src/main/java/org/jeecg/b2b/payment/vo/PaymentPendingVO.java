package org.jeecg.b2b.payment.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(value = "待确认收款列表项")
public class PaymentPendingVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "支付记录ID")
    private String paymentId;

    @ApiModelProperty(value = "平台内部交易号")
    private String tradeNo;

    @ApiModelProperty(value = "门店订单ID")
    private String storeOrderId;

    @ApiModelProperty(value = "门店订单号")
    private String orderNo;

    @ApiModelProperty(value = "门店ID")
    private String storeId;

    @ApiModelProperty(value = "应付金额")
    private BigDecimal paymentAmount;

    @ApiModelProperty(value = "支付方式")
    private String paymentMethod;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
