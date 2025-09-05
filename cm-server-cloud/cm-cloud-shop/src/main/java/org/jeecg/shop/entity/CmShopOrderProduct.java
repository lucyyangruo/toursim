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
 * @Description: cm_shop_order_product
 * @Author: jeecg-boot
 * @Date: 2024-09-10
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_order_product")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "cm_shop_order_product对象", description = "cm_shop_order_product")
public class CmShopOrderProduct implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private java.lang.String id;
    /**
     * 商品id
     */
    @Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    private java.lang.String productId;
    /**
     * 商品名称
     */
    @Excel(name = "商品名称", width = 15)
    @ApiModelProperty(value = "商品名称")
    private java.lang.String productName;
    /**
     * 商品封面图id
     */
    @Excel(name = "商品封面图id", width = 15)
    @ApiModelProperty(value = "商品封面图id")
    private java.lang.String imageId;
    /**
     * 库存计算方式(10下单减库存 20付款减库存)
     */
    @Excel(name = "库存计算方式(10下单减库存 20付款减库存)", width = 15)
    @ApiModelProperty(value = "库存计算方式(10下单减库存 20付款减库存)")
    private java.lang.String deductStockType;
    /**
     * 规格类型(10单规格 20多规格)
     */
    @Excel(name = "规格类型(10单规格 20多规格)", width = 15)
    @ApiModelProperty(value = "规格类型(10单规格 20多规格)")
    private java.lang.String specType;
    /**
     * 商品sku标识
     */
    @Excel(name = "商品sku标识", width = 15)
    @ApiModelProperty(value = "商品sku标识")
    private java.lang.String specSkuId;
    /**
     * 商品规格id
     */
    @Excel(name = "商品规格id", width = 15)
    @ApiModelProperty(value = "商品规格id")
    private java.lang.String productSkuId;
    /**
     * 商品规格信息
     */
    @Excel(name = "商品规格信息", width = 15)
    @ApiModelProperty(value = "商品规格信息")
    private java.lang.String productAttr;
    /**
     * 商品详情
     */
    @Excel(name = "商品详情", width = 15)
    @ApiModelProperty(value = "商品详情")
    private java.lang.String content;
    /**
     * 商品编码
     */
    @Excel(name = "商品编码", width = 15)
    @ApiModelProperty(value = "商品编码")
    private java.lang.String productNo;
    /**
     * 商品价格(单价)
     */
    @Excel(name = "商品价格(单价)", width = 15)
    @ApiModelProperty(value = "商品价格(单价)")
    private java.math.BigDecimal productPrice;
    /**
     * 商品划线价
     */
    @Excel(name = "商品划线价", width = 15)
    @ApiModelProperty(value = "商品划线价")
    private java.math.BigDecimal linePrice;
    /**
     * 商品重量(Kg)
     */
    @Excel(name = "商品重量(Kg)", width = 15)
    @ApiModelProperty(value = "商品重量(Kg)")
    private java.lang.Double productWeight;
    /**
     * 是否存在会员等级折扣
     */
    @Excel(name = "是否存在会员等级折扣", width = 15)
    @ApiModelProperty(value = "是否存在会员等级折扣")
    private java.lang.Integer isUserGrade;
    /**
     * 会员折扣比例(0-10)
     */
    @Excel(name = "会员折扣比例(0-10)", width = 15)
    @ApiModelProperty(value = "会员折扣比例(0-10)")
    private java.lang.Integer gradeRatio;
    /**
     * 会员折扣的商品单价
     */
    @Excel(name = "会员折扣的商品单价", width = 15)
    @ApiModelProperty(value = "会员折扣的商品单价")
    private java.math.BigDecimal gradeProductPrice;
    /**
     * 会员折扣的总额差
     */
    @Excel(name = "会员折扣的总额差", width = 15)
    @ApiModelProperty(value = "会员折扣的总额差")
    private java.math.BigDecimal gradeTotalMoney;
    /**
     * 积分金额
     */
    @Excel(name = "积分金额", width = 15)
    @ApiModelProperty(value = "积分金额")
    private java.math.BigDecimal pointsMoney;
    /**
     * 积分抵扣数量
     */
    @Excel(name = "积分抵扣数量", width = 15)
    @ApiModelProperty(value = "积分抵扣数量")
    private java.lang.Integer pointsNum;
    /**
     * 赠送的积分数量
     */
    @Excel(name = "赠送的积分数量", width = 15)
    @ApiModelProperty(value = "赠送的积分数量")
    private java.lang.Integer pointsBonus;
    /**
     * 购买数量
     */
    @Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private java.lang.Integer totalNum;
    /**
     * 商品总价(数量×单价)
     */
    @Excel(name = "商品总价(数量×单价)", width = 15)
    @ApiModelProperty(value = "商品总价(数量×单价)")
    private java.math.BigDecimal totalPrice;
    /**
     * 实际付款价(折扣和优惠后)
     */
    @Excel(name = "实际付款价(折扣和优惠后)", width = 15)
    @ApiModelProperty(value = "实际付款价(折扣和优惠后)")
    private java.math.BigDecimal totalPayPrice;
    /**
     * 供应商金额
     */
    @Excel(name = "供应商金额", width = 15)
    @ApiModelProperty(value = "供应商金额")
    private java.math.BigDecimal supplierMoney;
    /**
     * 平台结算金额
     */
    @Excel(name = "平台结算金额", width = 15)
    @ApiModelProperty(value = "平台结算金额")
    private java.math.BigDecimal sysMoney;
    /**
     * 是否已评价(0否 1是)
     */
    @Excel(name = "是否已评价(0否 1是)", width = 15)
    @ApiModelProperty(value = "是否已评价(0否 1是)")
    private java.lang.String isComment;
    /**
     * 订单id
     */
    @Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private java.lang.String orderId;
    /**
     * 用户id
     */
    @Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private java.lang.String userId;
    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
    /**
     * 修改人
     */
    @ApiModelProperty(value = "修改人")
    private java.lang.String updateBy;
    /**
     * 修改时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
    /**
     * 0表示未删除,1表示删除
     */
    @Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private java.lang.Integer delFlag;
    /**
     * 租户id
     */
    @Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private java.lang.String tenantId;

    @ApiModelProperty(value = "订单申请售后状态(0进行中 10已拒绝 20已完成 30已取消)")
    @TableField(exist = false)
    private String orderRefundStatus;
    @ApiModelProperty(value = "订单申请售后标识(true：可申请 false：不可申请)")
    @TableField(exist = false)
    private Boolean orderRefundFlag = false;
    @ApiModelProperty(value = "订单申请售后单id")
    @TableField(exist = false)
    private String orderRefundId;
}
