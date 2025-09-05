package org.jeecg.shop.service;

import org.jeecg.shop.entity.CmShopOrderProduct;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_shop_order_product
 * @Author: jeecg-boot
 * @Date:   2024-09-10
 * @Version: V1.0
 */
public interface ICmShopOrderProductService extends IService<CmShopOrderProduct> {

    Boolean saveShopOrderProduct(CmShopOrderProduct cmShopOrderProduct);
}
