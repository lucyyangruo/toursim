package org.jeecg.b2b.payment.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel(value = "人工确认收款请求")
public class ManualConfirmVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "支付记录ID", required = true)
    private String paymentId;

    @ApiModelProperty(value = "实际到账金额", required = true)
    private BigDecimal actualAmount;

    @ApiModelProperty(value = "确认人")
    private String confirmBy;

    @ApiModelProperty(value = "备注")
    private String remark;
}
