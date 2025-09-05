package org.jeecg.shop.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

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
 * @Description: 订单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
@Data
@TableName("cm_live_orders")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_orders对象", description="订单信息")
public class CmLiveOrders implements Serializable {
    private static final long serialVersionUID = 1L;

	/**订单id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "订单id")
    private java.lang.String id;
    /**订单编号*/
    @ApiModelProperty(value = "订单编号")
    private java.lang.String orderNo;
	/**订单所属人*/
	@Excel(name = "订单所属人", width = 15)
    @ApiModelProperty(value = "订单所属人")
    private java.lang.String userId;
	/**服务类型id*/
	@Excel(name = "服务类型id", width = 15)
    @ApiModelProperty(value = "服务类型id")
    private java.lang.String serveTypeId;
	/**服务类型名称*/
	@Excel(name = "服务类型名称", width = 15)
    @ApiModelProperty(value = "服务类型名称")
    private java.lang.String serveTypeName;
	/**服务项id*/
	@Excel(name = "服务项id", width = 15)
    @ApiModelProperty(value = "服务项id")
    private java.lang.String serveItemId;
	/**服务项名称*/
	@Excel(name = "服务项名称", width = 15)
    @ApiModelProperty(value = "服务项名称")
    private java.lang.String serveItemName;
	/**服务项图片*/
	@Excel(name = "服务项图片", width = 15)
    @ApiModelProperty(value = "服务项图片")
    private java.lang.String serveItemImg;
	/**服务单位*/
	@Excel(name = "服务单位", width = 15)
    @ApiModelProperty(value = "服务单位")
    private java.lang.String unit;

	/**服务id*/
	@Excel(name = "服务id", width = 15)
    @ApiModelProperty(value = "服务id")
    private java.lang.String serveId;
	/**订单状态，0：待支付，1：派单中，2：待服务，3：服务中，4：待评价，5：订单完成，6：已取消，7：已关闭*/
	@Excel(name = "订单状态", width = 15)
    @ApiModelProperty(value = "订单状态")
    @Dict(dicCode = "live_order_status")
    private java.lang.String ordersStatus;
	/**支付状态，0：待支付，1：支付成功，2：已关闭，3：退款成功*/
	@Excel(name = "支付状态，0：待支付，1：支付成功，2：已关闭，3：退款成功", width = 15)
    @ApiModelProperty(value = "支付状态，0：待支付，1：支付成功，2：已关闭，3：退款成功")
    @Dict(dicCode = "live_pay_status")
    private java.lang.String payStatus;
	/**退款状态*/
	@Excel(name = "refundStatus", width = 15)
    @ApiModelProperty(value = "refundStatus")
    private java.lang.String refundStatus;
	/**单价*/
	@Excel(name = "单价", width = 15)
    @ApiModelProperty(value = "单价")
    private java.math.BigDecimal price;
	/**购买数量*/
	@Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private java.lang.Integer purNum;
	/**订单总金额*/
	@Excel(name = "订单总金额", width = 15)
    @ApiModelProperty(value = "订单总金额")
    private java.math.BigDecimal totalAmount;
	/**实际支付金额*/
	@Excel(name = "实际支付金额", width = 15)
    @ApiModelProperty(value = "实际支付金额")
    private java.math.BigDecimal realPayAmount;
	/**优惠金额*/
	@Excel(name = "优惠金额", width = 15)
    @ApiModelProperty(value = "优惠金额")
    private java.math.BigDecimal discountAmount;
	/**城市编码*/
	@Excel(name = "城市编码", width = 15)
    @ApiModelProperty(value = "城市编码")
    private java.lang.String cityCode;
	/**服务详细地址*/
	@Excel(name = "服务详细地址", width = 15)
    @ApiModelProperty(value = "服务详细地址")
    private java.lang.String serveAddress;
	/**联系人手机号*/
	@Excel(name = "联系人手机号", width = 15)
    @ApiModelProperty(value = "联系人手机号")
    private java.lang.String contactsPhone;
	/**联系人姓名*/
	@Excel(name = "联系人姓名", width = 15)
    @ApiModelProperty(value = "联系人姓名")
    private java.lang.String contactsName;
	/**服务开始时间*/
	@Excel(name = "服务开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "服务开始时间")
    private java.util.Date serveStartTime;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @ApiModelProperty(value = "经度")
    private java.lang.Double lon;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @ApiModelProperty(value = "纬度")
    private java.lang.Double lat;
	/**支付时间*/
	@Excel(name = "支付时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "支付时间")
    private java.util.Date payTime;
	/**评价时间*/
	@Excel(name = "评价时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "评价时间")
    private java.util.Date evaluationTime;
    @ApiModelProperty("用户可用余额")
    private BigDecimal balance;
	/**评价状态 0:未评价  1:已评价*/
	@Excel(name = "评价状态 0:未评价  1:已评价", width = 15)
    @ApiModelProperty(value = "评价状态 0:未评价  1:已评价")
    private java.lang.Integer evaluationStatus;
	/**支付服务交易单号*/
	@Excel(name = "支付服务交易单号", width = 15)
    @ApiModelProperty(value = "支付服务交易单号")
    private String tradingOrderNo;
	/**第三方支付的交易号*/
	@Excel(name = "第三方支付的交易号", width = 15)
    @ApiModelProperty(value = "第三方支付的交易号")
    private java.lang.String transactionId;
	/**支付服务退款单号*/
	@Excel(name = "支付服务退款单号", width = 15)
    @ApiModelProperty(value = "支付服务退款单号")
    private java.lang.Integer refundNo;
	/**第三方支付的退款单号*/
	@Excel(name = "第三方支付的退款单号", width = 15)
    @ApiModelProperty(value = "第三方支付的退款单号")
    private java.lang.String refundId;
	/**支付渠道*/
	@Excel(name = "支付渠道", width = 15)
    @ApiModelProperty(value = "支付渠道")
    private java.lang.String tradingChannel;
	/**用户端是否展示，1：展示，0：隐藏*/
	@Excel(name = "用户端是否展示，1：展示，0：隐藏", width = 15)
    @ApiModelProperty(value = "用户端是否展示，1：展示，0：隐藏")
    private java.lang.Integer display;
	/**排序字段，serve_start_time秒级时间戳+订单id后六位*/
	@Excel(name = "排序字段，serve_start_time秒级时间戳+订单id后六位", width = 15)
    @ApiModelProperty(value = "排序字段，serve_start_time秒级时间戳+订单id后六位")
    private java.lang.Integer sortBy;
	/**实际服务完成时间*/
	@Excel(name = "实际服务完成时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "实际服务完成时间")
    private java.util.Date realServeEndTime;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private java.lang.String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
	/**0表示未删除,1表示删除*/
	@Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private java.lang.Integer delFlag;
    @TableField(exist = false)
    private java.lang.String supplierId;
    @ApiModelProperty(value = "支付截止时间")
    private String payEndTime;
    @ApiModelProperty(value = "优惠券id")
    private String couponId;
}
