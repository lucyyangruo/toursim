package org.jeecg.common.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
    private String rechargeAmount;

    /*
    微信openId
     */
    private String openId;

}