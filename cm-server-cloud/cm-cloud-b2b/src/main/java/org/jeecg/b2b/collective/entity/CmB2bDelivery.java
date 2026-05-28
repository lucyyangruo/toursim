package org.jeecg.b2b.collective.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
@TableName("cm_b2b_delivery")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "发货收货单", description = "V1供应商直发门店")
public class CmB2bDelivery implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "发货单编号")
    private String deliveryNo;

    @ApiModelProperty(value = "集采单ID")
    private String collectiveOrderId;

    @ApiModelProperty(value = "集采明细ID")
    private String collectiveItemId;

    @ApiModelProperty(value = "收货门店ID")
    private String storeId;

    @ApiModelProperty(value = "发货供应商ID")
    private String supplierId;

    @TableField(exist = false)
    @ApiModelProperty(value = "发货供应商名称")
    private String supplierName;

    @TableField(exist = false)
    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "发货仓库ID")
    private String warehouseId;

    @ApiModelProperty(value = "履约模式 1=供应商直发门店 2=经平台云仓")
    private Integer deliveryMode;

    @ApiModelProperty(value = "本次发货数量")
    private Integer deliveryQty;

    @ApiModelProperty(value = "门店实际收货数量")
    private Integer receivedQty;

    @ApiModelProperty(value = "物流公司")
    private String logisticsCompany;

    @ApiModelProperty(value = "快递/物流单号")
    private String trackingNo;

    @ApiModelProperty(value = "状态 0=待发货 1=已发货 2=门店已确认收货 3=异常")
    private Integer status;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "发货时间")
    private Date shippedTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "收货确认时间")
    private Date receivedTime;

    @ApiModelProperty(value = "收货备注")
    private String receiveRemark;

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

    @TableLogic
    @ApiModelProperty(value = "删除标志 0=正常 1=删除")
    private Integer delFlag;
}
