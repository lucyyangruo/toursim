package org.jeecg.shop.service.impl;

import org.jeecg.shop.entity.CmShopOrderProduct;
import org.jeecg.shop.mapper.CmShopOrderProductMapper;
import org.jeecg.shop.service.ICmShopOrderProductService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_shop_order_product
 * @Author: jeecg-boot
 * @Date:   2024-09-10
 * @Version: V1.0
 */
@Service
public class CmShopOrderProductServiceImpl extends ServiceImpl<CmShopOrderProductMapper, CmShopOrderProduct> implements ICmShopOrderProductService {

    @Override
    public Boolean saveShopOrderProduct(CmShopOrderProduct cmShopOrderProduct) {
        return baseMapper.saveShopOrderProduct(cmShopOrderProduct);
    }
}
