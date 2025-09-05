package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.shop.entity.CmShopUserCoupon;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 用户优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
public interface ICmShopUserCouponService extends IService<CmShopUserCoupon> {

    Boolean receive(String couponId);

    IPage<CmShopUserCoupon> queryPageList(Page<CmShopUserCoupon> page, QueryWrapper<CmShopUserCoupon> queryWrapper);

    List<CmShopUserCoupon> queryMyCouponList();
}
