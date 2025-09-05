package org.jeecg.shop.entity;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 旅游产品订单记录
 * @Author: jeecg-boot
 * @Date:   2024-11-06
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_tourism_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_tourism_order对象", description="旅游产品订单记录")
public class CmShopTourismOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**订单id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "订单id")
    private String id;
	/**订单号*/
	@Excel(name = "订单号", width = 15)
    @ApiModelProperty(value = "订单号")
    private String orderNo;
	/**商品总金额(不含优惠折扣)*/
	@Excel(name = "商品总金额(不含优惠折扣)", width = 15)
    @ApiModelProperty(value = "商品总金额(不含优惠折扣)")
    private BigDecimal totalPrice;
	/**订单金额(含优惠折扣)*/
	@Excel(name = "订单金额(含优惠折扣)", width = 15)
    @ApiModelProperty(value = "订单金额(含优惠折扣)")
    private BigDecimal orderPrice;
	/**积分抵扣金额*/
	@Excel(name = "积分抵扣金额", width = 15)
    @ApiModelProperty(value = "积分抵扣金额")
    private BigDecimal pointsMoney;
	/**积分抵扣数量*/
	@Excel(name = "积分抵扣数量", width = 15)
    @ApiModelProperty(value = "积分抵扣数量")
    private Integer pointsNum;
	/**实际付款金额*/
	@Excel(name = "实际付款金额", width = 15)
    @ApiModelProperty(value = "实际付款金额")
    private BigDecimal payPrice;
	/**支付方式(10余额支付 20微信支付)*/
	@Excel(name = "支付方式(10余额支付 20微信支付)", width = 15)
    @ApiModelProperty(value = "支付方式(10余额支付 20微信支付)")
    @Dict(dicCode = "payment_type")
    private String payType;
	/**支付来源,mp,wx*/
	@Excel(name = "支付来源,mp,wx", width = 15)
    @ApiModelProperty(value = "支付来源,mp,wx")
    private String paySource;
	/**付款状态(10未付款 20已付款)*/
	@Excel(name = "付款状态(10未付款 20已付款)", width = 15)
    @ApiModelProperty(value = "付款状态(10未付款 20已付款)")
    @Dict(dicCode = "pay_status")
    private String payStatus;
	/**付款时间*/
	@Excel(name = "付款时间", width = 15)
    @ApiModelProperty(value = "付款时间")
    private String payTime;
	/**订单状态10=>进行中，20=>已经取消，30=>已完成*/
	@Excel(name = "订单状态10=>进行中，20=>已经取消，30=>已完成", width = 15)
    @ApiModelProperty(value = "订单状态10=>进行中，20=>已经取消，30=>已完成")
    @Dict(dicCode = "order_status")
    private String orderStatus;
	/**赠送的积分数量*/
	@Excel(name = "赠送的积分数量", width = 15)
    @ApiModelProperty(value = "赠送的积分数量")
    private Integer pointsBonus;
	/**微信支付交易号*/
	@Excel(name = "微信支付交易号", width = 15)
    @ApiModelProperty(value = "微信支付交易号")
    private String transactionId;
	/**是否已评价(0否 1是)*/
	@Excel(name = "是否已评价(0否 1是)", width = 15)
    @ApiModelProperty(value = "是否已评价(0否 1是)")
    private String isComment;
	/**预约时间*/
	@Excel(name = "预约时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "预约时间")
    private Date reservationTime;
	/**预约时间段*/
	@Excel(name = "预约时间段", width = 15)
    @ApiModelProperty(value = "预约时间段")
    private String reservationTimeSlot;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private String userId;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String supplierId;
	/**余额抵扣金额*/
	@Excel(name = "余额抵扣金额", width = 15)
    @ApiModelProperty(value = "余额抵扣金额")
    private BigDecimal balance;
	/**支付订单号*/
	@Excel(name = "支付订单号", width = 15)
    @ApiModelProperty(value = "支付订单号")
    private String tradeNo;
	/**优惠券id*/
	@Excel(name = "优惠券id", width = 15)
    @ApiModelProperty(value = "优惠券id")
    private String couponId;
	/**优惠券抵扣金额*/
	@Excel(name = "优惠券抵扣金额", width = 15)
    @ApiModelProperty(value = "优惠券抵扣金额")
    private BigDecimal couponMoney;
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
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private String tenantId;
    /**订单来源(10普通 20积分 30拼团 40砍价 50秒杀 60礼包购)*/
    @Dict(dicCode = "order_source")
    private String orderSource;
    //买家留言
    private String buyerRemark;
    /**支付截止时间*/
    @Excel(name = "支付截止时间", width = 15)
    @ApiModelProperty(value = "支付截止时间")
    private String payEndTime;
    @TableField(exist = false)
    private CmShopOrderTourismProduct orderTourismProduct;
    @TableField(exist = false)
    private String nickName;
    @Excel(name = "在线支付金额", width = 15)
    @ApiModelProperty(value = "在线支付金额")
    private BigDecimal onlineMoney;
    private String contactName;
    private String contactPhone;
}
