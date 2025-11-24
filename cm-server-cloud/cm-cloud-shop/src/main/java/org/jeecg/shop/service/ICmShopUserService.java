package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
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

    Boolean prepaidCardPayResultHandle(String messageBody);

    Boolean prepaidCardsPay(CmGuaranteeConsumeParam param);
}
