package org.jeecg.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_user")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_user对象", description="移动端商城用户信息")
public class CmShopUser implements Serializable {
    private static final long serialVersionUID = 1L;

	/**用户id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "用户id")
    private String id;
	/**微信openid(唯一标示)*/
	@Excel(name = "微信openid(唯一标示)", width = 15)
    @ApiModelProperty(value = "微信openid(唯一标示)")
    private String openId;
	/**微信公众号openid*/
	@Excel(name = "微信公众号openid", width = 15)
    @ApiModelProperty(value = "微信公众号openid")
    private String mpopenId;
	/**openappid*/
	@Excel(name = "openappid", width = 15)
    @ApiModelProperty(value = "openappid")
    private String appopenId;
	/**微信开放平台id*/
	@Excel(name = "微信开放平台id", width = 15)
    @ApiModelProperty(value = "微信开放平台id")
    private String unionId;
	/**苹果用户*/
	@Excel(name = "苹果用户", width = 15)
    @ApiModelProperty(value = "苹果用户")
    private String appUser;
	/**注册来源*/
	@Excel(name = "注册来源", width = 15)
    @ApiModelProperty(value = "注册来源")
    private String regSource;
	/**微信昵称*/
	@Excel(name = "微信昵称", width = 15)
    @ApiModelProperty(value = "微信昵称")
    private String nickname;
	/**手机号*/
	@Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private String mobile;
	/**盐值*/
	@Excel(name = "盐值", width = 15)
    @ApiModelProperty(value = "盐值")
    private String salt;
	/**密码*/
	@Excel(name = "密码", width = 15)
    @ApiModelProperty(value = "密码")
    private String password;
	/**微信头像*/
	@Excel(name = "微信头像", width = 15)
    @ApiModelProperty(value = "微信头像")
    private String avatarurl;
	/**性别0=女1=男2=未知*/
	@Excel(name = "性别", width = 15, dicCode = "sex")
	@Dict(dicCode = "sex")
    @ApiModelProperty(value = "性别0=女1=男2=未知")
    private Integer gender;
	/**国家*/
	@Excel(name = "国家", width = 15)
    @ApiModelProperty(value = "国家")
    private String country;
	/**省份*/
	@Excel(name = "省份", width = 15)
    @ApiModelProperty(value = "省份")
    private String province;
	/**城市*/
	@Excel(name = "城市", width = 15)
    @ApiModelProperty(value = "城市")
    private String city;
	/**默认收货地址*/
	@Excel(name = "默认收货地址", width = 15)
    @ApiModelProperty(value = "默认收货地址")
    private String addressId;
	/**用户可用余额*/
	@Excel(name = "用户可用余额", width = 15)
    @ApiModelProperty(value = "用户可用余额")
    private BigDecimal balance;
	/**用户可用积分*/
	@Excel(name = "用户可用积分", width = 15)
    @ApiModelProperty(value = "用户可用积分")
    private Integer points;
    /**用户充值积分*/
    @Excel(name = "充值积分", width = 15)
    @ApiModelProperty(value = "充值积分")
    private Integer rechargePoints;
	/**用户总支付的金额*/
	@Excel(name = "用户总支付的金额", width = 15)
    @ApiModelProperty(value = "用户总支付的金额")
    private BigDecimal payMoney;
	/**实际消费的金额(不含退款)*/
	@Excel(name = "实际消费的金额(不含退款)", width = 15)
    @ApiModelProperty(value = "实际消费的金额(不含退款)")
    private BigDecimal expendMoney;
	/**会员等级id*/
	@Excel(name = "会员等级", width = 15)
    @Dict(dictTable = "cm_shop_user_grade", dicCode = "id", dicText = "name", ds = "slave")
    @ApiModelProperty(value = "会员等级")
    private String gradeId;
	/**推荐人id*/
	@Excel(name = "推荐人id", width = 15)
    @ApiModelProperty(value = "推荐人id")
    private Integer refereeId;
	/**累计积分*/
	@Excel(name = "累计积分", width = 15)
    @ApiModelProperty(value = "累计积分")
    private Integer totalPoints;
	/**总邀请人数*/
	@Excel(name = "总邀请人数", width = 15)
    @ApiModelProperty(value = "总邀请人数")
    private Integer totalInvite;
	/**已冻结佣金*/
	@Excel(name = "已冻结佣金", width = 15)
    @ApiModelProperty(value = "已冻结佣金")
    private BigDecimal freezeMoney;
	/**累积提现佣金*/
	@Excel(name = "累积提现佣金", width = 15)
    @ApiModelProperty(value = "累积提现佣金")
    private BigDecimal cashMoney;
	/**供应商状态1普通用户2供应商*/
	@Excel(name = "供应商状态1普通用户2供应商", width = 15)
    @ApiModelProperty(value = "供应商状态1普通用户2供应商")
    private Integer userType;
	/**虚拟币，刷礼物*/
	@Excel(name = "虚拟币，刷礼物", width = 15)
    @ApiModelProperty(value = "虚拟币，刷礼物")
    private Integer giftMoney;
	/**小程序id*/
	@Excel(name = "小程序id", width = 15)
    @ApiModelProperty(value = "小程序id")
    private Integer appId;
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
