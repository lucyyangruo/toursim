package org.jeecg.shop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopOrderProduct;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_shop_order_product
 * @Author: jeecg-boot
 * @Date:   2024-09-10
 * @Version: V1.0
 */
public interface CmShopOrderProductMapper extends BaseMapper<CmShopOrderProduct> {

    boolean saveShopOrderProduct(CmShopOrderProduct cmShopOrderProduct);
}
