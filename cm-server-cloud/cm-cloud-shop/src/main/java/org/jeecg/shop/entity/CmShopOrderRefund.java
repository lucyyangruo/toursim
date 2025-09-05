package org.jeecg.shop.entity;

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
 * @Description: 售后单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_order_refund")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_order_refund对象", description="售后单记录表")
public class CmShopOrderRefund implements Serializable {
    private static final long serialVersionUID = 1L;

	/**售后单id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "售后单id")
    private String id;
	/**订单id*/
	@Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private String orderId;
	/**订单商品id*/
	@Excel(name = "订单商品id", width = 15)
    @ApiModelProperty(value = "订单商品id")
    private String orderProductId;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private String userId;
	/**售后类型(10退货退款 20换货 30退款)*/
	@Excel(name = "售后类型(10退货退款 20换货 30退款)", width = 15)
    @ApiModelProperty(value = "售后类型(10退货退款 20换货 30退款)")
    @Dict(dicCode = "refund_type")
    private String type;
	/**用户申请原因(说明)*/
	@Excel(name = "用户申请原因(说明)", width = 15)
    @ApiModelProperty(value = "用户申请原因(说明)")
    private String applyDesc;
	/**商家审核状态(0待审核 10已同意 20已拒绝)*/
	@Excel(name = "商家审核状态(0待审核 10已同意 20已拒绝)", width = 15)
    @ApiModelProperty(value = "商家审核状态(0待审核 10已同意 20已拒绝)")
    @Dict(dicCode = "is_agree")
    private String isAgree;
	/**商家拒绝原因(说明)*/
	@Excel(name = "商家拒绝原因(说明)", width = 15)
    @ApiModelProperty(value = "商家拒绝原因(说明)")
    private String refuseDesc;
	/**实际退款金额*/
	@Excel(name = "实际退款金额", width = 15)
    @ApiModelProperty(value = "实际退款金额")
    private BigDecimal refundMoney;
	/**用户是否发货(0未发货 1已发货)*/
	@Excel(name = "用户是否发货(0未发货 1已发货)", width = 15)
    @ApiModelProperty(value = "用户是否发货(0未发货 1已发货)")
    @Dict(dicCode = "is_user_send")
    private String isUserSend;
	/**用户发货时间*/
	@Excel(name = "用户发货时间", width = 15)
    @ApiModelProperty(value = "用户发货时间")
    private String sendTime;
	/**用户发货物流公司id*/
	@Excel(name = "用户发货物流公司id", width = 15)
    @ApiModelProperty(value = "用户发货物流公司id")
    private String expressId;
	/**用户发货物流单号*/
	@Excel(name = "用户发货物流单号", width = 15)
    @ApiModelProperty(value = "用户发货物流单号")
    private String expressNo;
	/**商家收货状态(0未收货 1已收货)*/
	@Excel(name = "商家收货状态(0未收货 1已收货)", width = 15)
    @ApiModelProperty(value = "商家收货状态(0未收货 1已收货)")
    @Dict(dicCode = "is_receipt")
    private String isReceipt;
	/**售后单状态(0进行中 10已拒绝 20已完成 30已取消)*/
	@Excel(name = "售后单状态(0进行中 10已拒绝 20已完成 30已取消)", width = 15)
    @ApiModelProperty(value = "售后单状态(0进行中 10已拒绝 20已完成 30已取消)")
    @Dict(dicCode = "refund_status")
    private String status;
	/**平台发货时间*/
	@Excel(name = "平台发货时间", width = 15)
    @ApiModelProperty(value = "平台发货时间")
    private String deliverTime;
	/**平台发货物流公司id*/
	@Excel(name = "平台发货物流公司id", width = 15)
    @ApiModelProperty(value = "平台发货物流公司id")
    private String sendExpressId;
	/**平台发货物流单号*/
	@Excel(name = "平台发货物流单号", width = 15)
    @ApiModelProperty(value = "平台发货物流单号")
    private String sendExpressNo;
	/**平台是否发货(0未发货 1已发货)*/
	@Excel(name = "平台是否发货(0未发货 1已发货)", width = 15)
    @ApiModelProperty(value = "平台是否发货(0未发货 1已发货)")
    private String isPlateSend;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String shopSupplierId;
	/**10申请平台介入20同意30拒绝*/
	@Excel(name = "10申请平台介入20同意30拒绝", width = 15)
    @ApiModelProperty(value = "10申请平台介入20同意30拒绝")
    private String plateStatus;
	/**平台备注*/
	@Excel(name = "平台备注", width = 15)
    @ApiModelProperty(value = "平台备注")
    private String plateDesc;
	/**退款号*/
	@Excel(name = "退款号", width = 15)
    @ApiModelProperty(value = "退款号")
    private String outRefundNo;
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
    private String refundTime;
    @TableField(exist = false)
    private String orderNo;
    @TableField(exist = false)
    private String permissionSql;
    //订单标识(shop：商品，restaurant：餐饮)
    @TableField(exist = false)
    private String orderRefundFlag;
    //是否为小程序订单
    @TableField(exist = false)
    private Boolean isOrderRefundApp = false;
}
