package org.jeecg.shop.entity;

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
 * @Description: 订单l旅游产品记录表
 * @Author: jeecg-boot
 * @Date:   2024-12-09
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_order_tourism_product")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_order_tourism_product对象", description="订单l旅游产品记录表")
public class CmShopOrderTourismProduct implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private String id;
	/**商品id*/
	@Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    private String productId;
	/**商品名称*/
	@Excel(name = "商品名称", width = 15)
    @ApiModelProperty(value = "商品名称")
    private String productName;
	/**商品封面图id*/
	@Excel(name = "商品封面图id", width = 15)
    @ApiModelProperty(value = "商品封面图id")
    private String imageId;
	/**库存计算方式(10下单减库存 20付款减库存)*/
	@Excel(name = "库存计算方式(10下单减库存 20付款减库存)", width = 15)
    @ApiModelProperty(value = "库存计算方式(10下单减库存 20付款减库存)")
    private String deductStockType;
	/**规格类型(10单规格 20多规格)*/
	@Excel(name = "规格类型(10单规格 20多规格)", width = 15)
    @ApiModelProperty(value = "规格类型(10单规格 20多规格)")
    private String specType;
	/**商品规格信息*/
	@Excel(name = "商品规格信息", width = 15)
    @ApiModelProperty(value = "商品规格信息")
    private String productAttr;
	/**商品详情*/
	@Excel(name = "商品详情", width = 15)
    @ApiModelProperty(value = "商品详情")
    private String content;
	/**商品编码*/
	@Excel(name = "商品编码", width = 15)
    @ApiModelProperty(value = "商品编码")
    private String productNo;
	/**商品价格(单价)*/
	@Excel(name = "商品价格(单价)", width = 15)
    @ApiModelProperty(value = "商品价格(单价)")
    private BigDecimal productPrice;
	/**商品划线价*/
	@Excel(name = "商品划线价", width = 15)
    @ApiModelProperty(value = "商品划线价")
    private BigDecimal linePrice;
	/**是否存在会员等级折扣*/
	@Excel(name = "是否存在会员等级折扣", width = 15)
    @ApiModelProperty(value = "是否存在会员等级折扣")
    private Integer isUserGrade;
	/**会员折扣比例(0-10)*/
	@Excel(name = "会员折扣比例(0-10)", width = 15)
    @ApiModelProperty(value = "会员折扣比例(0-10)")
    private Integer gradeRatio;
	/**会员折扣的商品单价*/
	@Excel(name = "会员折扣的商品单价", width = 15)
    @ApiModelProperty(value = "会员折扣的商品单价")
    private BigDecimal gradeProductPrice;
	/**会员折扣的总额差*/
	@Excel(name = "会员折扣的总额差", width = 15)
    @ApiModelProperty(value = "会员折扣的总额差")
    private BigDecimal gradeTotalMoney;
	/**积分金额*/
	@Excel(name = "积分金额", width = 15)
    @ApiModelProperty(value = "积分金额")
    private BigDecimal pointsMoney;
	/**积分抵扣数量*/
	@Excel(name = "积分抵扣数量", width = 15)
    @ApiModelProperty(value = "积分抵扣数量")
    private Integer pointsNum;
	/**赠送的积分数量*/
	@Excel(name = "赠送的积分数量", width = 15)
    @ApiModelProperty(value = "赠送的积分数量")
    private Integer pointsBonus;
	/**购买数量*/
	@Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private Integer totalNum;
	/**商品总价(数量×单价)*/
	@Excel(name = "商品总价(数量×单价)", width = 15)
    @ApiModelProperty(value = "商品总价(数量×单价)")
    private BigDecimal totalPrice;
	/**实际付款价(折扣和优惠后)*/
	@Excel(name = "实际付款价(折扣和优惠后)", width = 15)
    @ApiModelProperty(value = "实际付款价(折扣和优惠后)")
    private BigDecimal totalPayPrice;
	/**供应商金额*/
	@Excel(name = "供应商金额", width = 15)
    @ApiModelProperty(value = "供应商金额")
    private BigDecimal supplierMoney;
	/**平台结算金额*/
	@Excel(name = "平台结算金额", width = 15)
    @ApiModelProperty(value = "平台结算金额")
    private BigDecimal sysMoney;
	/**是否已评价(0否 1是)*/
	@Excel(name = "是否已评价(0否 1是)", width = 15)
    @ApiModelProperty(value = "是否已评价(0否 1是)")
    private String isComment;
	/**订单id*/
	@Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private String orderId;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private String userId;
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
}
