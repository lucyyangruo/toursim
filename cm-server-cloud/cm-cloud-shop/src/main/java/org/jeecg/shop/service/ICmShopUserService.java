package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.shop.entity.CmShopUser;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
public interface ICmShopUserService extends IService<CmShopUser> {

    Boolean recharge(JSONObject jsonObject);

    JSONObject queryShopUserByUserId(String userId);


    Boolean rechargeResultHandle(String messageBody);

    Boolean prepaidCardsPay(CmGuaranteeConsumeParam param);
    /*
    构建通联支付KA客户版充值相关参数 参考文档 https://prodoc.allinpay.com/doc/1516/
     */
    CmRechargeRequestParam buildRechargeRequestParams(RechargeInfoVo rechargeInfoVo);
}
