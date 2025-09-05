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
 * @Description: 优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_coupon")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_coupon对象", description="优惠券记录表")
public class CmShopCoupon implements Serializable {
    private static final long serialVersionUID = 1L;

	/**优惠券id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "优惠券id")
    private String id;
	/**优惠券名称*/
	@Excel(name = "优惠券名称", width = 15)
    @ApiModelProperty(value = "优惠券名称")
    private String name;
	/**优惠券颜色(10蓝 20红 30紫 40黄)*/
	@Excel(name = "优惠券颜色(10蓝 20红 30紫 40黄)", width = 15, dicCode = "coupon_type")
	@Dict(dicCode = "coupon_color")
    @ApiModelProperty(value = "优惠券颜色(10蓝 20红 30紫 40黄)")
    private String color;
	/**商户id*/
	@Excel(name = "商户id", width = 15)
    @ApiModelProperty(value = "商户id")
    private String supplierId;
	/**优惠券类型(10满减券 20折扣券)*/
	@Excel(name = "优惠券类型(10满减券 20折扣券)", width = 15, dicCode = "coupon_color")
	@Dict(dicCode = "coupon_type")
    @ApiModelProperty(value = "优惠券类型(10满减券 20折扣券)")
    private String couponType;
	/**满减券-减免金额*/
	@Excel(name = "满减券-减免金额", width = 15)
    @ApiModelProperty(value = "满减券-减免金额")
    private BigDecimal reducePrice;
	/**折扣券-折扣率(0-100)*/
	@Excel(name = "折扣券-折扣率(0-100)", width = 15)
    @ApiModelProperty(value = "折扣券-折扣率(0-100)")
    private Integer discount;
	/**最低消费金额*/
	@Excel(name = "最低消费金额", width = 15)
    @ApiModelProperty(value = "最低消费金额")
    private BigDecimal minPrice;
	/**到期类型(10领取后生效 20固定时间)*/
	@Excel(name = "到期类型(10领取后生效 20固定时间)", width = 15)
    @ApiModelProperty(value = "到期类型(10领取后生效 20固定时间)")
    private String expireType;
	/**领取后生效-有效天数*/
	@Excel(name = "领取后生效-有效天数", width = 15)
    @ApiModelProperty(value = "领取后生效-有效天数")
    private Integer expireDay;
	/**创建时间*/
	@Excel(name = "创建时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private String startTime;
	/**更新时间*/
	@Excel(name = "更新时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "更新时间")
    private String endTime;
	/**适用范围(10全部商品 20指定商品 30指定分类)*/
	@Excel(name = "适用范围", width = 15)
    @ApiModelProperty(value = "适用范围(10全部商品 20指定商品 30指定分类)")
    private String applyRange;
	/**限制商品id*/
	@Excel(name = "限制商品id", width = 15)
    @ApiModelProperty(value = "限制商品id")
    private String productIds;
	/**限制分类id*/
	@Excel(name = "限制分类id", width = 15)
    @ApiModelProperty(value = "限制分类id")
    private String categoryIds;
	/**发放总数量(-1为不限制)*/
	@Excel(name = "发放总数量(-1为不限制)", width = 15)
    @ApiModelProperty(value = "发放总数量(-1为不限制)")
    private Integer totalNum;
	/**已领取数量*/
	@Excel(name = "已领取数量", width = 15)
    @ApiModelProperty(value = "已领取数量")
    private Integer receiveNum;
	/**排序方式(数字越小越靠前)*/
	@Excel(name = "排序方式(数字越小越靠前)", width = 15)
    @ApiModelProperty(value = "排序方式(数字越小越靠前)")
    private Integer sort;
	/**是否显示领券中心，0否1是*/
	@Excel(name = "是否显示领券中心，0否1是", width = 15)
    @ApiModelProperty(value = "是否显示领券中心，0否1是")
    private String showCenter;
	/**优惠限制0不显示1不可与促销同时2不可与等级优惠同时3不可于促销和等级同时*/
	@Excel(name = "优惠限制0不显示1不可与促销同时2不可与等级优惠同时3不可于促销和等级同时", width = 15)
    @ApiModelProperty(value = "优惠限制0不显示1不可与促销同时2不可与等级优惠同时3不可于促销和等级同时")
    private String freeLimit;
    /**优惠券分类*/
    @Excel(name = "优惠券分类", width = 15)
    @ApiModelProperty(value = "优惠券分类（1：购物券  2： 服务券 3 旅游卷 4：餐饮卷")
    private String couponCategory;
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
    private List<String> effectiveTimeList;
    @TableField(exist = false)
    private String permissionSql;
    @TableField(exist = false)
    private List<CmShopProduct> productList;
    @TableField(exist = false)
    @ApiModelProperty(value = "用户是否可以领取优惠卷标识")
    private Boolean receiveFlag;
    @ApiModelProperty(value = "小程序来源")
    @TableField(exist = false)
    private Boolean sourceApp = false;
}
