package org.jeecg.b2b.settlement.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "利润汇总VO", description = "指定时间范围内的利润汇总数据")
public class ProfitSummaryVO {

    @ApiModelProperty(value = "集采单总数")
    private Long totalOrders;

    @ApiModelProperty(value = "门店结算金额合计")
    private BigDecimal totalStoreAmount;

    @ApiModelProperty(value = "供应商结算金额合计")
    private BigDecimal totalSupplierAmount;

    @ApiModelProperty(value = "佣金合计")
    private BigDecimal totalCommission;

    @ApiModelProperty(value = "毛利润合计")
    private BigDecimal totalGrossProfit;

    @ApiModelProperty(value = "平均利润率")
    private BigDecimal avgProfitRate;

    @ApiModelProperty(value = "每日趋势列表（服务层填充）")
    private List<ProfitTrendVO> trend;
}
