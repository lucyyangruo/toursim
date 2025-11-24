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
 * @Description: cm_inventory_return
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
@Data
@TableName("cm_inventory_return")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_return对象", description="cm_inventory_return")
public class CmInventoryReturn implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**采购订单id*/
	@Excel(name = "采购订单id", width = 15)
    @ApiModelProperty(value = "采购订单id")
    @Dict(dictTable = "cm_inventory_order", dicText = "order_name", dicCode = "id", ds = "slave")
    private String orderId;
	/**收货单id*/
	@Excel(name = "收货单id", width = 15)
    @ApiModelProperty(value = "收货单id")
    @Dict(dictTable = "cm_inventory_receipt", dicText = "receipt_code", dicCode = "id", ds = "slave")
    private String receiptId;
	/**退货类型（退货、换货）*/
	@Excel(name = "退货类型（退货、换货）", width = 15)
    @ApiModelProperty(value = "退货类型（退货、换货）")
    @Dict(dicCode = "return_type")
    private String type;
	/**退货状态（待提交、待处理、已驳回、已取消、已完成）*/
	@Excel(name = "退货状态（待提交、待处理、已驳回、已取消、已完成）", width = 15)
    @ApiModelProperty(value = "退货状态（待提交、待处理、已驳回、已取消、已完成）")
    @Dict(dicCode = "return_status")
    private String status;
	/**退货原因*/
	@Excel(name = "退货原因", width = 15)
    @ApiModelProperty(value = "退货原因")
    private String reason;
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
