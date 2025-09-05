package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.entity.CmShopUserCoupon;
import org.jeecg.shop.entity.ShopUserBalance;
import org.jeecg.shop.entity.ShopUserPoints;
import org.jeecg.shop.mapper.CmShopUserMapper;
import org.jeecg.shop.service.ICmShopUserCouponService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.service.IShopUserBalanceService;
import org.jeecg.shop.service.IShopUserPointsService;
import org.jeecg.shop.vo.CmShopUserVo;
import org.jeecg.shop.vo.ShopUserParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Service
public class CmShopUserServiceImpl extends ServiceImpl<CmShopUserMapper, CmShopUser> implements ICmShopUserService {

    @Autowired
    private IShopUserBalanceService userBalanceService;
    @Autowired
    private IShopUserPointsService userPointsService;
    @Autowired
    private ICmShopUserCouponService userCouponService;

    @Override
    public Boolean recharge(JSONObject jsonObject) {
        ShopUserParam userParam = JSON.parseObject(jsonObject.toJSONString(), ShopUserParam.class);
        if (userParam.getSource() == 0) {
            return rechargeToBalance(userParam);
        } else if (userParam.getSource() == 1) {
            return rechargeToPoints(userParam);
        }
        return false;
    }

    @Override
    public JSONObject queryShopUserByUserId(String userId) {
        CmShopUser user = this.getById(userId);
        if (oConvertUtils.isEmpty(user)) {
            return new JSONObject();
        }
        CmShopUserVo userVo = new CmShopUserVo();
        BeanUtils.copyProperties(user, userVo);
        long couponNum = userCouponService.count(new LambdaQueryWrapper<CmShopUserCoupon>().eq(CmShopUserCoupon::getUserId, user.getId()).eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
        userVo.setCouponNum(couponNum);
        return (JSONObject) JSON.toJSON(userVo);
    }

    /**
     * 修改用户余额
     * @param userParam
     * @return
     */
    private Boolean rechargeToBalance(ShopUserParam userParam) {
        CmShopUser user = getById(userParam.getUserId());
        BigDecimal balance = user.getBalance();
        BigDecimal money = userParam.getMoney();
        if (money == null || money.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("请输入正确的金额");
        }
        // 判断充值方式，计算最终金额
        if ("inc".equals(userParam.getBalanceMode())) {
            balance = user.getBalance().add(money);
        } else if ("dec".equals(userParam.getBalanceMode())) {
            balance = balance.subtract(money).compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : balance.subtract(money);
            money = money.negate();
        } else {
            balance = money;
        }
        // 更新账户余额
        user.setBalance(balance);
        updateById(user);
        // 更新记录
        ShopUserBalance userBalanceLog = new ShopUserBalance();
        userBalanceLog.setScene(30);
        userBalanceLog.setUserId(userParam.getUserId());
        userBalanceLog.setMoney(money);
        userBalanceLog.setRemark(userParam.getBalanceRemark());
        userBalanceLog.setDelFlag(CommonConstant.DEL_FLAG_0);
        return userBalanceService.save(userBalanceLog);
    }

    /**
     * 修改用户积分
     * @param userParam
     * @return
     */
    private Boolean rechargeToPoints(ShopUserParam userParam) {
        CmShopUser user = getById(userParam.getUserId());
        Integer points = user.getPoints();
        Integer value = userParam.getValue();
        if (value == null || value < 0) {
            throw new RuntimeException("请输入正确的积分");
        }
        // 判断充值方式，计算最终积分
        if ("inc".equals(userParam.getPointsMode())) {
            points = points + value;
        } else if ("dec".equals(userParam.getPointsMode())) {
            points = points - value;
            value = -value;
        } else {
            points = value;
        }
        // 更新账户积分
        user.setPoints(points);
        this.updateById(user);
        // 更新记录
        ShopUserPoints userPointsLog = new ShopUserPoints();
        userPointsLog.setUserId(userParam.getUserId());
        userPointsLog.setValue(value);
        userPointsLog.setDescription("后台管理员操作");
        userPointsLog.setRemark(userParam.getPointsRemark());
        userPointsLog.setDelFlag(CommonConstant.DEL_FLAG_0);
        return userPointsService.save(userPointsLog);
    }
}
