package org.jeecg.inventory.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: cm_inventory_sales_return_order_item
 * @Author: jeecg-boot
 * @Date:   2025-11-13
 * @Version: V1.0
 */
@Data
@TableName("cm_inventory_sales_return_order_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_sales_return_order_item对象", description="cm_inventory_sales_return_order_item")
public class CmInventorySalesReturnOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**退货订单id*/
	@Excel(name = "退货订单id", width = 15)
    @ApiModelProperty(value = "退货订单id")
    private java.lang.String returnOrderId;
    /**采购订单id*/
    private String procurementOrderId;

	/**商品id*/
	@Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    @Dict(dictTable = "cm_inventory_product_archive", dicCode = "id", dicText = "product_name",ds = "slave")
    private java.lang.String productId;
	/**退货数量*/
	@Excel(name = "退货数量", width = 15)
    @ApiModelProperty(value = "退货数量")
    private java.lang.Integer returnQuantity;
	/**退货单价*/
	@Excel(name = "退货单价", width = 15)
    @ApiModelProperty(value = "退货单价")
    private java.math.BigDecimal unitPrice;
	/**明细小计*/
	@Excel(name = "明细小计", width = 15)
    @ApiModelProperty(value = "明细小计")
    private java.math.BigDecimal subtotal;
	/**仓库id*/
	@Excel(name = "仓库id", width = 15)
    @ApiModelProperty(value = "仓库id")
    @Dict(dictTable = "cm_inventory_warehouse", dicCode = "id", dicText = "warehouse_name",ds = "slave")
    private java.lang.String warehouseId;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
    /**创建时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
    /**修改时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
    /**0表示未删除,1表示删除*/
    @Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private Integer delFlag;
}
