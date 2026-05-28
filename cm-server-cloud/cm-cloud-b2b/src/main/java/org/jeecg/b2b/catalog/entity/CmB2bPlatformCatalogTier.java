package org.jeecg.b2b.catalog.entity;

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
@TableName("cm_b2b_platform_catalog_tier")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "平台目录阶梯价", description = "平台对门店的阶梯价策略，与供应商报价阶梯完全独立")
public class CmB2bPlatformCatalogTier implements Serializable, PriceTierCalculator.TierItem {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "关联目录商品 ID")
    private String catalogId;

    @ApiModelProperty(value = "阶梯最低数量（含）")
    private Integer minQty;

    @ApiModelProperty(value = "阶梯最高数量（NULL 表示无上限）")
    private Integer maxQty;

    @ApiModelProperty(value = "该阶梯对门店的单价")
    private BigDecimal unitPrice;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
