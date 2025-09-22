package org.jeecg.shop.entity;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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
 * @Description: 订单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-09
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_order_cope对象", description="订单记录表")
public class CmShopOrder implements Serializable {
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
	/**实际付款金额(包含运费)*/
	@Excel(name = "实际付款金额(包含运费)", width = 15)
    @ApiModelProperty(value = "实际付款金额(包含运费)")
    private BigDecimal payPrice;
	/**后台修改的订单金额（差价）*/
	@Excel(name = "后台修改的订单金额（差价）", width = 15)
    @ApiModelProperty(value = "后台修改的订单金额（差价）")
    private BigDecimal updatePrice;
	/**买家留言*/
	@Excel(name = "买家留言", width = 15)
    @ApiModelProperty(value = "买家留言")
    private String buyerRemark;
	/**支付方式(10余额支付 20微信支付)*/
	@Excel(name = "支付方式(10余额支付 20微信支付)", width = 15)
    @ApiModelProperty(value = "支付方式(10余额支付 20微信支付)")
    @Dict(dicCode = "payment_type")
    private String payType;
	/**支付来源,mp,wx*/
	@Excel(name = "支付来源,mp,wx", width = 15)
    @ApiModelProperty(value = "支付来源,(mp：微信公众号,wx：微信支付,ye：余额,zfb：支付宝)")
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
	/**支付截止时间*/
	@Excel(name = "支付截止时间", width = 15)
    @ApiModelProperty(value = "支付截止时间")
    private String payEndTime;
	/**配送方式(10快递配送 20上门自提 30无需物流)*/
	@Excel(name = "配送方式(10快递配送 20上门自提 30无需物流)", width = 15)
    @ApiModelProperty(value = "配送方式(10快递配送 20上门自提 30无需物流)")
    @Dict(dicCode = "delivery_type")
    private String deliveryType;
	/**自提门店id*/
	@Excel(name = "自提门店id", width = 15)
    @ApiModelProperty(value = "自提门店id")
    private String extractStoreId;
	/**核销店员id*/
	@Excel(name = "核销店员id", width = 15)
    @ApiModelProperty(value = "核销店员id")
    private String extractClerkId;
	/**运费金额*/
	@Excel(name = "运费金额", width = 15)
    @ApiModelProperty(value = "运费金额")
    private BigDecimal expressPrice;
	/**物流公司id*/
	@Excel(name = "物流公司id", width = 15)
    @ApiModelProperty(value = "物流公司id")
    private String expressId;
	/**物流公司*/
	@Excel(name = "物流公司", width = 15)
    @ApiModelProperty(value = "物流公司")
    private String expressCompany;
	/**物流单号*/
	@Excel(name = "物流单号", width = 15)
    @ApiModelProperty(value = "物流单号")
    private String expressNo;
	/**发货状态(10未发货 20已发货)*/
	@Excel(name = "发货状态(10未发货 20已发货)", width = 15)
    @ApiModelProperty(value = "发货状态(10未发货 20已发货)")
    @Dict(dicCode = "delivery_status")
    private String deliveryStatus;
	/**发货时间*/
	@Excel(name = "发货时间", width = 15)
    @ApiModelProperty(value = "发货时间")
    private String deliveryTime;
	/**收货状态(10未收货 20已收货)*/
	@Excel(name = "收货状态(10未收货 20已收货)", width = 15)
    @ApiModelProperty(value = "收货状态(10未收货 20已收货)")
    @Dict(dicCode = "receipt_status")
    private String receiptStatus;
	/**收货时间*/
	@Excel(name = "收货时间", width = 15)
    @ApiModelProperty(value = "收货时间")
    private String receiptTime;
	/**订单状态10=>进行中，20=>已经取消，30=>已完成*/
	@Excel(name = "订单状态10=>进行中，20=>已经取消，30=>已完成", width = 15)
    @ApiModelProperty(value = "订单状态10=>进行中，20=>已经取消，30=>已完成")
    @Dict(dicCode = "order_status")
    private String orderStatus;
	/**赠送的积分数量*/
	@Excel(name = "赠送的积分数量", width = 15)
    @ApiModelProperty(value = "赠送的积分数量")
    private Integer pointsBonus;
	/**订单是否已结算(0未结算 1已结算)*/
	@Excel(name = "订单是否已结算(0未结算 1已结算)", width = 15)
    @ApiModelProperty(value = "订单是否已结算(0未结算 1已结算)")
    private String isSettled;
	/**微信支付交易号*/
	@Excel(name = "微信支付交易号", width = 15)
    @ApiModelProperty(value = "微信支付交易号")
    private String transactionId;
	/**是否已评价(0否 1是)*/
	@Excel(name = "是否已评价(0否 1是)", width = 15)
    @ApiModelProperty(value = "是否已评价(0否 1是)")
    private String isComment;
	/**订单来源(10普通 20积分 30拼团 40砍价 50秒杀 60礼包购)*/
	@Excel(name = "订单来源(10普通 20积分 30拼团 40砍价 50秒杀 60礼包购)", width = 15)
    @ApiModelProperty(value = "订单来源(10普通 20积分 30拼团 40砍价 50秒杀 60礼包购)")
    @Dict(dicCode = "order_source")
    private String orderSource;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private String userId;
	/**拼团等活动失败退款*/
	@Excel(name = "拼团等活动失败退款", width = 15)
    @ApiModelProperty(value = "拼团等活动失败退款")
    private Integer isRefund;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String supplierId;
	/**供应商结算金额,支付金额-平台结算金额*/
	@Excel(name = "供应商结算金额,支付金额-平台结算金额", width = 15)
    @ApiModelProperty(value = "供应商结算金额,支付金额-平台结算金额")
    private BigDecimal supplierMoney;
	/**平台结算金额*/
	@Excel(name = "平台结算金额", width = 15)
    @ApiModelProperty(value = "平台结算金额")
    private BigDecimal sysMoney;
	/**商家取消订单备注*/
	@Excel(name = "商家取消订单备注", width = 15)
    @ApiModelProperty(value = "商家取消订单备注")
    private String cancelRemark;
	/**是否自动发货1自动0手动*/
	@Excel(name = "是否自动发货1自动0手动", width = 15)
    @ApiModelProperty(value = "是否自动发货1自动0手动")
    private String virtualAuto;
	/**虚拟物品内容*/
	@Excel(name = "虚拟物品内容", width = 15)
    @ApiModelProperty(value = "虚拟物品内容")
    private String virtualContent;
	/**余额抵扣金额*/
	@Excel(name = "余额抵扣金额", width = 15)
    @ApiModelProperty(value = "余额抵扣金额")
    private BigDecimal balance;
	/**在线支付金额*/
	@Excel(name = "在线支付金额", width = 15)
    @ApiModelProperty(value = "在线支付金额")
    private BigDecimal onlineMoney;
	/**退款金额*/
	@Excel(name = "退款金额", width = 15)
    @ApiModelProperty(value = "退款金额")
    private BigDecimal refundMoney;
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
    @TableField(exist = false)
    private List<CmShopOrderProduct> orderProductList;
    @TableField(exist = false)
    private CmShopOrderAddress orderAddressInfo;
    @TableField(exist = false)
    private String nickName;
    @TableField(exist = false)
    private String orderType;
    @TableField(exist = false)
    private String productId;
    @TableField(exist = false)
    private String expressName;
    @TableField(exist = false)
    private String permissionSql;
    @ApiModelProperty(value = "订单标识(shop：商品，restaurant：餐饮)")
    private String orderFlag;
    //是否为小程序订单
    @TableField(exist = false)
    private Boolean isOrderApp = false;
    @TableField(exist = false)
    @ApiModelProperty(value = "开启的支付类型")
    private List<String> payTypes;
    @TableField(exist = false)
    @ApiModelProperty(value = "支付截止时间（分钟）")
    private Long payEndTimeStr;
    @ApiModelProperty(value = "订单标签")
    @TableField(exist = false)
    private String orderLabel;
    //预支付类型
    private String inPayType;
    private String remark;
    @TableField(exist = false)
    private Map<String,Object> extraData;
}
