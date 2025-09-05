package org.jeecg.shop.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 拼单成员信息
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_group_member")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_group_member对象", description="拼单成员信息")
public class CmShopGroupMember implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**拼单用户id*/
	@Excel(name = "拼单用户id", width = 15)
    @ApiModelProperty(value = "拼单用户id")
    private String userId;
	/**是否发起人*/
	@Excel(name = "是否发起人", width = 15)
    @ApiModelProperty(value = "是否发起人")
    private Integer isPromoter;
	/**拼单id*/
	@Excel(name = "拼单id", width = 15)
    @ApiModelProperty(value = "拼单id")
    private String groupOrderId;

    /**购买数量*/
    @Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private Integer purchaseQuantity;
    /**是否发起人*/
    @Excel(name = "使用优惠卷id", width = 15)
    @ApiModelProperty(value = "使用优惠卷id")
    private String coupon;
    /**是否发起人*/
    @Excel(name = "价格", width = 15)
    @ApiModelProperty(value = "价格")
    private Integer price;

	/**支付时限*/
	@Excel(name = "支付时限", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "支付时限")
    private Date paymentLimitTime;
	/**支付状态（0未付/1已付）*/
	@Excel(name = "支付状态（1未付/2已付/3超时/4取消）", width = 15)
    @ApiModelProperty(value = "支付状态（1未付/2已付/3超时/4取消）")
    @Dict(dicCode = "payment_status")
    private String paymentStatus;

    /**商户订单号*/
    @Excel(name = "商户退款单号", width = 15)
    @ApiModelProperty(value = "商户退款单号")
    private String outRefundNo;
    /**微信支付退款号*/
    @Excel(name = "微信支付退款号", width = 15)
    @ApiModelProperty(value = "微信支付退款号")
    private String refundId;

    /**商户订单号*/
    @Excel(name = "商户订单号", width = 15)
    @ApiModelProperty(value = "商户订单号")
    private String outTradeNo;
    /**微信支付订单号*/
    @Excel(name = "微信支付订单号", width = 15)
    @ApiModelProperty(value = "微信支付订单号")
    private String transactionId;
    /**微信支付订单号*/
    @Excel(name = "预支付交易会话ID", width = 15)
    @ApiModelProperty(value = "预支付交易会话ID")
    private String prepayId;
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
