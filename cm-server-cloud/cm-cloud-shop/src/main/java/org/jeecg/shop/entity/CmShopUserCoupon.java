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
 * @Description: 用户优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_user_coupon")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_user_coupon对象", description="用户优惠券记录表")
public class CmShopUserCoupon implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private String id;
	/**优惠券id*/
	@Excel(name = "优惠券id", width = 15)
    @ApiModelProperty(value = "优惠券id")
    private String couponId;
	/**优惠券名称*/
	@Excel(name = "优惠券名称", width = 15)
    @ApiModelProperty(value = "优惠券名称")
    private String name;
	/**优惠券颜色(10蓝 20红 30紫 40黄)*/
	@Excel(name = "优惠券颜色(10蓝 20红 30紫 40黄)", width = 15)
    @ApiModelProperty(value = "优惠券颜色(10蓝 20红 30紫 40黄)")
    @Dict(dicCode = "coupon_color")
    private String color;
	/**优惠券类型(10满减券 20折扣券)*/
	@Excel(name = "优惠券类型(10满减券 20折扣券)", width = 15)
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
	/**适用范围(10全部商品 20指定商品)*/
	@Excel(name = "适用范围(10全部商品 20指定商品)", width = 15)
    @ApiModelProperty(value = "适用范围(10全部商品 20指定商品)")
    private String applyRange;
	/**是否过期(0未过期 1已过期)*/
	@Excel(name = "是否过期(0未过期 1已过期)", width = 15)
    @ApiModelProperty(value = "是否过期(0未过期 1已过期)")
    private String isExpire;
	/**是否已使用(0未使用 1已使用)*/
	@Excel(name = "是否已使用(0未使用 1已使用)", width = 15)
    @ApiModelProperty(value = "是否已使用(0未使用 1已使用)")
    private String isUse;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private String userId;
	/**应用id*/
	@Excel(name = "应用id", width = 15)
    @ApiModelProperty(value = "应用id")
    private Integer appId;
	/**商户id*/
	@Excel(name = "商户id", width = 15)
    @ApiModelProperty(value = "商户id")
    private String supplierId;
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
    private String userName;
    @ApiModelProperty(value = "优惠券分类（1：购物券  2： 服务券 3 旅游卷 4：餐饮卷）")
    private String couponCategory;
}
