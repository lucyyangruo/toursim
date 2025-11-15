package org.jeecg.shop.service;

import org.jeecg.shop.entity.ShopConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 第三方支付配置
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
public interface IShopConfigService extends IService<ShopConfig> {

    ShopConfig getConfigByType(String type);

}
