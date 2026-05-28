package org.jeecg.b2b.supplier.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.b2b.common.util.PriceTierCalculator;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_b2b_supplier_quote_tier")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "供应商报价阶梯", description = "供应商报价阶梯明细，量大价优")
public class CmB2bSupplierQuoteTier implements Serializable, PriceTierCalculator.TierItem {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "关联报价单 ID")
    private String quoteId;

    @ApiModelProperty(value = "阶梯最低数量（含）")
    private Integer minQty;

    @ApiModelProperty(value = "阶梯最高数量（null 表示无上限）")
    private Integer maxQty;

    @ApiModelProperty(value = "该阶梯单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
