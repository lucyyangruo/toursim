package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopCoupon;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.entity.CmShopProductCategory;
import org.jeecg.shop.entity.CmShopUserCoupon;
import org.jeecg.shop.mapper.CmShopCouponMapper;
import org.jeecg.shop.mapper.CmShopUserCouponMapper;
import org.jeecg.shop.service.ICmShopCouponService;
import org.jeecg.shop.service.ICmShopProductCategoryService;
import org.jeecg.shop.service.ICmShopProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
@Service
public class CmShopCouponServiceImpl extends ServiceImpl<CmShopCouponMapper, CmShopCoupon> implements ICmShopCouponService {

    @Autowired
    private ICmShopProductService productService;
    @Autowired
    private ICmShopProductCategoryService categoryService;
    @Autowired
    private CmShopUserCouponMapper userCouponMapper;

    @Override
    public void saveShopCoupon(CmShopCoupon cmShopCoupon) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<String> effectiveTimeList = cmShopCoupon.getEffectiveTimeList();
        if (!CollectionUtils.isEmpty(effectiveTimeList)){
            cmShopCoupon.setStartTime(effectiveTimeList.get(0));
            cmShopCoupon.setEndTime(effectiveTimeList.get(1));
        }
        cmShopCoupon.setDelFlag(CommonConstant.DEL_FLAG_0);
        cmShopCoupon.setSupplierId(user.getId());
        save(cmShopCoupon);
    }

    @Override
    @Transactional
    public void updateShopCouponById(CmShopCoupon cmShopCoupon) {
        List<String> effectiveTimeList = cmShopCoupon.getEffectiveTimeList();
        if (!CollectionUtils.isEmpty(effectiveTimeList)){
            cmShopCoupon.setStartTime(effectiveTimeList.get(0));
            cmShopCoupon.setEndTime(effectiveTimeList.get(1));
        }
        updateById(cmShopCoupon);
        List<CmShopUserCoupon> userCouponList = userCouponMapper.selectList(new LambdaQueryWrapper<CmShopUserCoupon>().eq(CmShopUserCoupon::getCouponId, cmShopCoupon.getId()).eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (!CollectionUtils.isEmpty(userCouponList)){
            for (CmShopUserCoupon userCoupon : userCouponList) {
                userCoupon.setColor(cmShopCoupon.getColor());
                userCoupon.setName(cmShopCoupon.getName());
                userCoupon.setCouponType(cmShopCoupon.getCouponType());
                userCoupon.setReducePrice(cmShopCoupon.getReducePrice());
                userCoupon.setDiscount(cmShopCoupon.getDiscount());
                userCoupon.setMinPrice(cmShopCoupon.getMinPrice());
                userCoupon.setExpireType(cmShopCoupon.getExpireType());
                userCoupon.setExpireDay(cmShopCoupon.getExpireDay());
                userCoupon.setStartTime(cmShopCoupon.getStartTime());
                userCoupon.setEndTime(cmShopCoupon.getEndTime());
                userCoupon.setApplyRange(cmShopCoupon.getApplyRange());
                userCouponMapper.updateById(userCoupon);
            }
        }
    }

    @Override
    public IPage<CmShopCoupon> queryPageList(Page<CmShopCoupon> page, CmShopCoupon cmShopCoupon) {

        QueryWrapper<CmShopCoupon> wrapper = new QueryWrapper<>();
        if (oConvertUtils.isNotEmpty(cmShopCoupon.getName())){
            wrapper.like("name", cmShopCoupon.getName());
        }
        if (oConvertUtils.isNotEmpty(cmShopCoupon.getCouponType())){
            wrapper.eq("coupon_type", cmShopCoupon.getCouponType());
        }
        if (oConvertUtils.isNotEmpty(cmShopCoupon.getCouponCategory())){
            wrapper.in("coupon_category", Arrays.asList(cmShopCoupon.getCouponCategory().split(",")));
        }
        QueryGenerator.installAuthMplus(wrapper, CmShopCoupon.class);
        wrapper.eq("del_flag", CommonConstant.DEL_FLAG_0);
        wrapper.orderByAsc("sort");
        Page<CmShopCoupon> couponPage = page(page, wrapper);
        List<CmShopCoupon> couponList = couponPage.getRecords();
        List<CmShopProduct> productList = new ArrayList<>();

        if (!CollectionUtils.isEmpty(couponList)){

            for (CmShopCoupon coupon : couponList) {
                String productIds = coupon.getProductIds();
                if (oConvertUtils.isNotEmpty(productIds)){
                    productList = productService.queryProductListByIds(Arrays.asList(productIds.split(",")));
                    List<String> categoryIdList = productList.stream().map(CmShopProduct::getCategoryId).collect(Collectors.toList());

                    if (!CollectionUtils.isEmpty(categoryIdList)){
                        Map<String, String> categoryMap = categoryService.list(new LambdaQueryWrapper<CmShopProductCategory>()
                                        .in(CmShopProductCategory::getId, categoryIdList)
                                        .eq(CmShopProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0))
                                .stream().collect(Collectors.toMap(CmShopProductCategory::getId, CmShopProductCategory::getName));

                        for (CmShopProduct product : productList) {
                            product.setCategoryStr(categoryMap.get(product.getCategoryId()));
                        }
                    }

                }
                if (cmShopCoupon.getSourceApp()){
                    LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                    //用户是否可以领取优惠卷标识
                    CmShopUserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getCouponId, coupon.getId())
                            .eq(CmShopUserCoupon::getUserId, user.getId())
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
                    if (oConvertUtils.isEmpty(userCoupon)){
                        coupon.setReceiveFlag(true);
                    }else {
                        coupon.setReceiveFlag(false);
                    }
                }
                coupon.setProductList(productList);
            }

        }
        return couponPage;
    }

}
