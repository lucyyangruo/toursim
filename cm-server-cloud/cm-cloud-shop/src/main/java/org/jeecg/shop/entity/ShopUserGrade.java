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
 * @Description: 会员等级信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_user_grade")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_user_grade对象", description="会员等级信息")
public class ShopUserGrade implements Serializable {
    private static final long serialVersionUID = 1L;

	/**等级ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "等级ID")
    private java.lang.String id;
	/**等级名称*/
	@Excel(name = "等级名称", width = 15)
    @ApiModelProperty(value = "等级名称")
    private java.lang.String name;
	/**是否开放0，否1是*/
	@Excel(name = "是否开放0，否1是", width = 15)
    @ApiModelProperty(value = "是否开放0，否1是")
    private java.lang.Integer openMoney;
	/**升级条件*/
	@Excel(name = "升级条件", width = 15)
    @ApiModelProperty(value = "升级条件")
    private java.lang.Integer upgradeMoney;
	/**积分是否开放0否1是*/
	@Excel(name = "积分是否开放0否1是", width = 15)
    @ApiModelProperty(value = "积分是否开放0否1是")
    private java.lang.Integer openPoints;
	/**累计积分升级*/
	@Excel(name = "累计积分升级", width = 15)
    @ApiModelProperty(value = "累计积分升级")
    private java.lang.Integer upgradePoints;
	/**邀请是否开放0否1是*/
	@Excel(name = "邀请是否开放0否1是", width = 15)
    @ApiModelProperty(value = "邀请是否开放0否1是")
    private java.lang.Integer openInvite;
	/**邀请人数升级*/
	@Excel(name = "邀请人数升级", width = 15)
    @ApiModelProperty(value = "邀请人数升级")
    private java.lang.Integer upgradeInvite;
	/**等级权益,百分比*/
	@Excel(name = "等级权益,百分比", width = 15)
    @ApiModelProperty(value = "等级权益,百分比")
    private java.lang.Integer equity;
	/**是否默认，1是，0否*/
	@Excel(name = "是否默认，1是，0否", width = 15)
    @ApiModelProperty(value = "是否默认，1是，0否")
    private java.lang.Integer isDefault;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**权重*/
	@Excel(name = "权重", width = 15)
    @ApiModelProperty(value = "权重")
    private java.lang.Integer weight;
	/**奖励积分*/
	@Excel(name = "奖励积分", width = 15)
    @ApiModelProperty(value = "奖励积分")
    private java.lang.Integer givePoints;
	/**程序id*/
	@Excel(name = "程序id", width = 15)
    @ApiModelProperty(value = "程序id")
    private java.lang.Integer appId;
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
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private java.lang.String tenantId;
}
