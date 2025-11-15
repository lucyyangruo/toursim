package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.shop.entity.ShopConfig;
import org.jeecg.shop.mapper.ShopConfigMapper;
import org.jeecg.shop.service.IShopConfigService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 第三方支付配置
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
@Service
public class ShopConfigServiceImpl extends ServiceImpl<ShopConfigMapper, ShopConfig> implements IShopConfigService {

    @Override
    public ShopConfig getConfigByType(String type) {
        return this.getOne(new LambdaQueryWrapper<ShopConfig>().eq(ShopConfig::getFlag, type));
    }
}
