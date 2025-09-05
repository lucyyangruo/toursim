package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.CmShopCoupon;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.entity.CmShopUserCoupon;
import org.jeecg.shop.mapper.CmShopUserCouponMapper;
import org.jeecg.shop.mapper.CmShopUserMapper;
import org.jeecg.shop.service.ICmShopCouponService;
import org.jeecg.shop.service.ICmShopUserCouponService;
import org.jeecg.shop.service.ICmShopUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 用户优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Service
public class CmShopUserCouponServiceImpl extends ServiceImpl<CmShopUserCouponMapper, CmShopUserCoupon> implements ICmShopUserCouponService {

    @Autowired
    private ICmShopCouponService cmShopCouponService;
    @Autowired
    private CmShopUserMapper shopUserMapper;

    @Override
    @Transactional
    public Boolean receive(String couponId) {

        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopCoupon shopCoupon = cmShopCouponService.getById(couponId);
        CmShopUserCoupon userCoupon = this.getOne(new LambdaQueryWrapper<CmShopUserCoupon>()
                .eq(CmShopUserCoupon::getCouponId, couponId).eq(CmShopUserCoupon::getUserId, user.getId())
                .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));

        if (oConvertUtils.isEmpty(shopCoupon)) {
            throw new RuntimeException("该优惠券不存在");
        }
        if (oConvertUtils.isNotEmpty(userCoupon)) {
            throw new RuntimeException("不可重复领取");
        }
        // 发放总数量
        Integer totalNum = shopCoupon.getTotalNum();
        // 已领取数量
        Integer receiveNum = shopCoupon.getReceiveNum();
        // 检查是否超过领取限制
        if (totalNum != -1 && receiveNum >= totalNum) {
            throw new RuntimeException("该优惠券已被领完");
        }

        CmShopUserCoupon newCoupon = new CmShopUserCoupon();
        BeanUtils.copyProperties(shopCoupon, newCoupon);
        newCoupon.setDelFlag(CommonConstant.DEL_FLAG_0);
        newCoupon.setCouponId(couponId);
        newCoupon.setUserId(user.getId());
        newCoupon.setCreateTime(new Date());
        newCoupon.setId(null);
        this.save(newCoupon);
        shopCoupon.setReceiveNum(receiveNum + 1);
        return cmShopCouponService.updateById(shopCoupon);
    }

    @Override
    public IPage<CmShopUserCoupon> queryPageList(Page<CmShopUserCoupon> page, QueryWrapper<CmShopUserCoupon> queryWrapper) {

        Page<CmShopUserCoupon> userCouponPage = page(page, queryWrapper);
        List<CmShopUserCoupon> userCouponList = userCouponPage.getRecords();

        if (!CollectionUtils.isEmpty(userCouponList)){

            List<String> shopUserIdList = userCouponList.stream().map(CmShopUserCoupon::getUserId).collect(Collectors.toList());
            Map<String, CmShopUser> shopUserMap = shopUserMapper.selectList(new LambdaQueryWrapper<CmShopUser>()
                            .in(CmShopUser::getId, shopUserIdList)
                            .eq(CmShopUser::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopUser::getId,i->i));

            for (CmShopUserCoupon userCoupon : userCouponList) {
                CmShopUser shopUser = shopUserMap.get(userCoupon.getUserId());
                if (oConvertUtils.isNotEmpty(shopUser)){
                    userCoupon.setUserName(shopUser.getNickname());
                }
            }
        }
        return userCouponPage;
    }

    @Override
    public List<CmShopUserCoupon> queryMyCouponList() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = shopUserMapper.selectById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        return list(new LambdaQueryWrapper<CmShopUserCoupon>().eq(CmShopUserCoupon::getUserId, user.getId()).eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
    }

}
