package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;

import java.math.BigDecimal;

/**
 * 个人中心
 */
@Data
@ApiModel(value="个人中心", description="个人中心")
public class CmShopUserVo {
    @ApiModelProperty(value = "姓名")
    private String nickname;
    @ApiModelProperty(value = "会员等级id")
    private String gradeId;
    @ApiModelProperty(value = "会员等级")
    private String gradeName;
    @ApiModelProperty(value = "手机号")
    private String mobile;
    @ApiModelProperty(value = "余额")
    private BigDecimal balance;
    @ApiModelProperty(value = "积分")
    private Integer points;
    @ApiModelProperty(value = "充值积分")
    private Integer rechargePoints;
    @ApiModelProperty(value = "优惠卷")
    private Long couponNum;
}
