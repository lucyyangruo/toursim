package org.jeecg.b2b.settlement.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "利润趋势VO", description = "按日统计的利润趋势数据")
public class ProfitTrendVO {

    @ApiModelProperty(value = "统计日期（yyyy-MM-dd）")
    private String statDate;

    @ApiModelProperty(value = "订单数量")
    private Long orderCount;

    @ApiModelProperty(value = "门店结算金额合计")
    private BigDecimal storeAmount;

    @ApiModelProperty(value = "供应商结算金额合计")
    private BigDecimal supplierAmount;

    @ApiModelProperty(value = "毛利润合计")
    private BigDecimal grossProfit;
}
