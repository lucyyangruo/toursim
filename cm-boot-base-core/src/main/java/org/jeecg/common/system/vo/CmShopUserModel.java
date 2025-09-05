package org.jeecg.common.system.vo;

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
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CmShopUserModel implements Serializable {
    private static final long serialVersionUID = 1L;

	/**用户id*/
    private String id;
	/**微信openid(唯一标示)*/
    private String openId;
	/**微信公众号openid*/
    private String mpopenId;
	/**openappid*/
    private String appopenId;
	/**微信开放平台id*/
    private String unionId;
	/**苹果用户*/
    private String appUser;
	/**注册来源*/
    private String regSource;
	/**微信昵称*/
    private String nickname;
	/**手机号*/
    private String mobile;
	/**盐值*/
    private String salt;
	/**密码*/
    private String password;
	/**微信头像*/
    private String avatarurl;
	/**性别0=女1=男2=未知*/
    private Integer gender;
	/**国家*/
    private String country;
	/**省份*/
    private String province;
	/**城市*/
    private String city;
	/**默认收货地址*/
    private Integer addressId;
	/**用户可用余额*/
    private BigDecimal balance;
	/**用户可用积分*/
    private Integer points;
	/**用户总支付的金额*/
    private BigDecimal payMoney;
	/**实际消费的金额(不含退款)*/
    private BigDecimal expendMoney;
	/**会员等级id*/
    private Integer gradeId;
	/**推荐人id*/
    private String refereeId;
	/**累计积分*/
    private Integer totalPoints;
	/**总邀请人数*/
    private Integer totalInvite;
	/**已冻结佣金*/
    private BigDecimal freezeMoney;
	/**累积提现佣金*/
    private BigDecimal cashMoney;
	/**供应商状态1普通用户2供应商*/
    private Integer userType;
	/**虚拟币，刷礼物*/
    private Integer giftMoney;
	/**小程序id*/
    private Integer appId;
    /**创建人*/
    private String createBy;
    /**创建时间*/
    private Date createTime;
    /**修改人*/
    private String updateBy;
    /**修改时间*/
    private Date updateTime;
    /**0表示未删除,1表示删除*/
    private Integer delFlag;
    /**租户id*/
    private String tenantId;
}
