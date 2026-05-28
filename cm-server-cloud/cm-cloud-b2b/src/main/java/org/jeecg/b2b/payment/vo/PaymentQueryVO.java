package org.jeecg.b2b.payment.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "待确认收款查询条件")
public class PaymentQueryVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "门店ID（可选过滤）")
    private String storeId;

    @ApiModelProperty(value = "起始日期 yyyy-MM-dd")
    private String startDate;

    @ApiModelProperty(value = "结束日期 yyyy-MM-dd")
    private String endDate;
}
