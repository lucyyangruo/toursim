package org.jeecg.b2b.settlement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName("cm_b2b_profit_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "利润记录", description = "按集采单汇总的利润核算记录")
public class CmB2bProfitRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "集采单ID")
    private String collectiveOrderId;

    @TableField(exist = false)
    @ApiModelProperty(value = "供应商名称（多个供应商以逗号分隔）")
    private String supplierName;

    @TableField(exist = false)
    @ApiModelProperty(value = "商品名称（多个商品以逗号分隔）")
    private String productName;

    @ApiModelProperty(value = "门店结算合计金额")
    private BigDecimal storeSettlementTotal;

    @ApiModelProperty(value = "供应商结算合计金额")
    private BigDecimal supplierSettlementTotal;

    @ApiModelProperty(value = "佣金合计")
    private BigDecimal commissionTotal;

    @ApiModelProperty(value = "毛利润（门店结算合计 - 供应商结算合计）")
    private BigDecimal grossProfit;

    @ApiModelProperty(value = "利润率（grossProfit / storeSettlementTotal）")
    private BigDecimal profitRate;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "核算时间")
    private Date calcTime;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
