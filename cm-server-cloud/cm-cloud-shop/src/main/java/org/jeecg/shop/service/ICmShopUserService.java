package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.common.system.vo.RechargeNotifyBizVO;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.vo.CmShopUserVo;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
public interface ICmShopUserService extends IService<CmShopUser> {

    Boolean recharge(JSONObject jsonObject);

    JSONObject queryShopUserByUserId(String userId);


    Boolean rechargeResultHandle(RechargeNotifyBizVO bizData);
}
