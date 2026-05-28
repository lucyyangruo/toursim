package org.jeecg.b2b.supplier.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "供应商报价提交VO")
public class QuoteSubmitVO {

    @NotBlank(message = "供应商ID不能为空")
    @ApiModelProperty(value = "供应商 ID", required = true)
    private String supplierId;

    @NotBlank(message = "商品ID不能为空")
    @ApiModelProperty(value = "商品 ID", required = true)
    private String productId;

    @NotNull(message = "最低起订量不能为空")
    @ApiModelProperty(value = "最低起订量", required = true)
    private Integer minOrderQty;

    @NotNull(message = "基础单价不能为空")
    @ApiModelProperty(value = "基础单价（无阶梯时生效，含税）", required = true)
    private BigDecimal basePrice;

    @ApiModelProperty(value = "币种，默认CNY")
    private String currency = "CNY";

    @NotNull(message = "报价有效期开始不能为空")
    @ApiModelProperty(value = "报价有效期开始", required = true)
    private Date validFrom;

    @NotNull(message = "报价有效期结束不能为空")
    @ApiModelProperty(value = "报价有效期结束", required = true)
    private Date validTo;

    @ApiModelProperty(value = "备货周期（天），默认3")
    private Integer leadTimeDays = 3;

    @ApiModelProperty(value = "供应商备注")
    private String remark;

    @ApiModelProperty(value = "报价阶梯列表（可为空，按 minQty 升序）")
    private List<TierVO> tiers;

    @Data
    @ApiModel(value = "报价阶梯")
    public static class TierVO {
        @NotNull(message = "阶梯最低数量不能为空")
        @ApiModelProperty(value = "阶梯最低数量（含）", required = true)
        private Integer minQty;

        @ApiModelProperty(value = "阶梯最高数量（null 表示无上限）")
        private Integer maxQty;

        @NotNull(message = "阶梯单价不能为空")
        @ApiModelProperty(value = "该阶梯单价", required = true)
        private BigDecimal unitPrice;
    }
}
