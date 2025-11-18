package org.jeecg.common.system.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 充值信息VO
 * </p>
 *
 * @Author XuJianYun
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class RechargeInfoVo {

    /**
     * 充值金额
     */
    @ApiModelProperty(value = "充值金额",required = true)
    @NotBlank(message = "充值金额不能为空！")
    private String rechargeAmount;

    /*
    微信openId
     */
    private String openId;

}