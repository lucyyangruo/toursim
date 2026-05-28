package org.jeecg.b2b.payment.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "创建支付记录请求")
public class PaymentCreateVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "门店订单ID", required = true)
    private String storeOrderId;
}
