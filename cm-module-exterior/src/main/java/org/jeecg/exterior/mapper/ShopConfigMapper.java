package org.jeecg.exterior.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.exterior.entity.ShopConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 第三方支付配置
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
public interface ShopConfigMapper extends BaseMapper<ShopConfig> {

    List<ShopConfig> getConfigsByTypes(@Param("list") List<String> configTypes);
}
