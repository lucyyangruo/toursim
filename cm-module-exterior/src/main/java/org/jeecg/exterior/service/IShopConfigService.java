package org.jeecg.exterior.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.exterior.entity.ShopConfig;

import java.util.List;

/**
 * @Description: 第三方支付配置
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
public interface IShopConfigService extends IService<ShopConfig> {

    ShopConfig getConfigByType(String type);

    List<ShopConfig> getConfigsByTypes(List<String> configTypes);
}
