package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.shop.entity.CmShopCoupon;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
public interface ICmShopCouponService extends IService<CmShopCoupon> {

    void saveShopCoupon(CmShopCoupon cmShopCoupon);

    void updateShopCouponById(CmShopCoupon cmShopCoupon);

    IPage<CmShopCoupon> queryPageList(Page<CmShopCoupon> page, CmShopCoupon cmShopCoupon);
}
