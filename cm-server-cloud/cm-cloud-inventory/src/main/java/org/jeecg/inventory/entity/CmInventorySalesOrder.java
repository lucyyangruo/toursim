package org.jeecg.inventory.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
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
 * @Description: 销售订单
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Data
@TableName("cm_inventory_sales_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_sales_order对象", description="销售订单")
public class CmInventorySalesOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**订单编号*/
	@Excel(name = "订单编号", width = 15)
    @ApiModelProperty(value = "订单编号")
    private java.lang.String orderCode;
	/**订单类型（线上 1 线下0）*/
	@Excel(name = "订单类型", width = 15)
    @ApiModelProperty(value = "订单类型")
    @Dict(dicCode = "order_type")
    private java.lang.String orderType;
	/**客户id*/
	@Excel(name = "客户id", width = 15)
    @ApiModelProperty(value = "客户id")
    @Dict(dictTable = "sys_user", dicCode = "id", dicText = "realname")
    private java.lang.String customerId;
	/**订单时间*/
	@Excel(name = "订单时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "订单时间")
    private java.util.Date orderDate;
	/**订单总金额*/
	@Excel(name = "订单总金额", width = 15)
    @ApiModelProperty(value = "订单总金额")
    private java.math.BigDecimal totalAmount;
	/**订单折扣金额*/
	@Excel(name = "订单折扣金额", width = 15)
    @ApiModelProperty(value = "订单折扣金额")
    private java.math.BigDecimal discount;
    /**订单状态*/
    @Excel(name = "订单状态", width = 15)
    @ApiModelProperty(value = "订单状态")
    @Dict(dicCode = "order_status")
    private String orderStatus;
	/**销售人员*/
	@Excel(name = "销售人员", width = 15)
    @ApiModelProperty(value = "销售人员")
    @Dict(dictTable = "sys_user", dicCode = "id", dicText = "realname")
    private java.lang.String salesperson;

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
    @TableField(exist = false)
    private List<CmInventorySalesOrderItem> items;
}
