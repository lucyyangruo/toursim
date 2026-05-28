package org.jeecg.b2b.stock.entity;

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
import java.util.Date;

@Data
@TableName("cm_b2b_stock_log")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "库存变动日志", description = "审计用，记录每次库存变动的原因和数量")
public class CmB2bStockLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "关联库存记录 ID")
    private String stockId;

    @ApiModelProperty(value = "供应商 ID")
    private String supplierId;

    @TableField(exist = false)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "商品 ID")
    private String productId;

    @TableField(exist = false)
    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "变动类型：LOCK=锁定 UNLOCK=解锁 DEDUCT=正式扣减 REPLENISH=补货")
    private String changeType;

    @ApiModelProperty(value = "变动数量（正=增加，负=减少）")
    private Integer changeQty;

    @ApiModelProperty(value = "变动前可售量")
    private Integer beforeAvailable;

    @ApiModelProperty(value = "变动后可售量")
    private Integer afterAvailable;

    @ApiModelProperty(value = "变动前锁定量")
    private Integer beforeLocked;

    @ApiModelProperty(value = "变动后锁定量")
    private Integer afterLocked;

    @ApiModelProperty(value = "关联业务单据 ID（订单/集采单等）")
    private String bizId;

    @ApiModelProperty(value = "业务类型：STORE_ORDER/COLLECTIVE_ORDER/DELIVERY")
    private String bizType;

    @ApiModelProperty(value = "操作人")
    private String operator;

    @ApiModelProperty(value = "备注")
    private String remark;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
