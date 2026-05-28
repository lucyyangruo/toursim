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
@TableName("cm_b2b_supplier_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "供应商可售库存账本", description = "平台维护的可售库存账本，非供应商实际库存")
public class CmB2bSupplierStock implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "供应商 ID")
    private String supplierId;

    @TableField(exist = false)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "商品 ID → cm_b2b_supplier_product.id")
    private String productId;

    @TableField(exist = false)
    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "实际仓库 ID（单仓可为空，多仓时填写）")
    private String warehouseId;

    @ApiModelProperty(value = "可售数量（实际可用）")
    private Integer availableQty;

    @ApiModelProperty(value = "锁定数量（已下单未发货）")
    private Integer lockedQty;

    @ApiModelProperty(value = "总量 = available_qty + locked_qty")
    private Integer totalQty;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "最近补货时间")
    private Date lastReplenishTime;

    @ApiModelProperty(value = "库存预警阈值")
    private Integer alertQty;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "修改人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
}
