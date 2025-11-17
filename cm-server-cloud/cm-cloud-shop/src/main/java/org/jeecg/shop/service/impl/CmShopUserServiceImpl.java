package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.exterior.vo.ChnlFrontParamInfo;
import org.jeecg.exterior.vo.CmRechargeRequestVo;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.entity.CmShopUserCoupon;
import org.jeecg.shop.entity.ShopUserBalance;
import org.jeecg.shop.entity.ShopUserPoints;
import org.jeecg.shop.mapper.CmShopUserMapper;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.CmShopUserVo;
import org.jeecg.shop.vo.ShopUserParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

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
    @Autowired
    private IShopUserGradeService userGradeService;
    @Autowired
    private IShopConfigService shopConfigService;
    @Autowired
    private ICmPaymentApi paymentApi;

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

    /**
     * 获取充值二维码链接
     * 处理流程：参数校验 -> 金额转换(元转分) -> 构建请求参数 -> 调用接口 -> 解析二维码
     *
     * @param rechargeInfoVo 前端传入的充值信息，包含充值金额（单位：元，字符串类型）
     * @return 支付二维码图片链接
     */
    public String getRechargeUrl(RechargeInfoVo rechargeInfoVo) {
        // 1. 校验输入参数合法性
        if (rechargeInfoVo == null || rechargeInfoVo.getRechargeAmount() == null || rechargeInfoVo.getRechargeAmount().trim().isEmpty()) {
            throw new RuntimeException("充值金额不能为空");
        }

        // 2. 将前端传入的元单位金额转换为分单位（解决浮点数精度问题）
        Long amountInFen;
        try {
            // 使用BigDecimal处理高精度计算，避免0.1元转分出现0.999...的问题
            BigDecimal yuanAmount = new BigDecimal(rechargeInfoVo.getRechargeAmount());
            // 元 * 100 转为分，四舍五入取整
            amountInFen = yuanAmount.multiply(new BigDecimal("100")).longValue();
        } catch (NumberFormatException e) {
            throw new RuntimeException("充值金额格式错误，必须为数字", e);
        }

        // 校验转换后的金额有效性（最小0.01元=1分）
        if (amountInFen < 1) {
            throw new RuntimeException("充值金额不能小于0.01元");
        }

        // 3. 构建充值请求参数对象
        CmRechargeRequestParam requestParam = new CmRechargeRequestParam();
        // 收款方标识：固定为平台B2C账户（根据接口文档要求）
        requestParam.setReceiverSignNum("#yunBizUserId_B2C#");
        // 账户类型：01表示簿记账户（接口文档规定，当receiverSignNum为固定值时必填）
        requestParam.setPlatAcctType("01");
        // 后台通知地址：支付结果异步回调接口
        requestParam.setRespUrl(shopConfigService.getConfigByType("recharge_resp_url").getContext());
        // 付款人会员编号：商户系统中的付款用户唯一标识
        //获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        requestParam.setSignNum(sysUser.getId());
        // 订单金额：单位分（订单金额=支付金额+营销金额，此处无营销金额，与支付金额一致）
        requestParam.setOrderAmount(amountInFen);
        requestParam.setPayAmount(amountInFen);
        requestParam.setPromotionAmount(0L);
        // 是否处理渠道手续费：0=不处理（仅对账户类型09有效，此处为01可不处理）
        requestParam.setIsHandleChannelFee("0");
        // 商品名称：快捷支付/H5收银台等场景必填
        requestParam.setGoodsName("会员账户充值-日常储值");
        // 商品描述：补充说明充值用途
        requestParam.setGoodsDesc("平台会员账户充值，可用于购买平台商品");
        String payModeUrl = shopConfigService.getConfigByType("pay_mode").getContext();
        // 支付模式配置：微信小程序支付（根据接口文档要求的格式设置）
        JSONObject payMode = new JSONObject();

        // 微信小程序支付参数（合并到一个对象中）
        JSONObject wechatMiniProgram = new JSONObject();
        wechatMiniProgram.put("limitPay", "no_credit"); // 限制不使用信用卡
        wechatMiniProgram.put("acct", rechargeInfoVo.getOpenId()); // 放入openId

        // 将微信小程序支付配置放入支付模式，键为支付方式标识（例如"WECHATPAY_MINIPROGRAM"）
        payMode.put("WECHATPAY_MINIPROGRAM", wechatMiniProgram);
        //微信正扫
//        payMode.put("SCAN_WEIXIN",wechatMiniProgram);

        // 微信小程序支付标识
        requestParam.setPayMode(payMode);

        try {
            // 4. 调用支付接口发起充值请求，获取响应
            CmRechargeRequestVo responseVo = paymentApi.rechargeRequest(requestParam);
            // 5. 解析响应中的二维码信息
            if (responseVo == null || responseVo.getChnlFrontParamInfo() == null) {
                throw new RuntimeException("支付接口未返回二维码信息");
            }
            // 将渠道参数信息JSON字符串解析为实体类
            ChnlFrontParamInfo chnlFrontParamInfo = JSON.parseObject(
                    responseVo.getChnlFrontParamInfo(),
                    ChnlFrontParamInfo.class
            );
            // 校验二维码链接有效性
            if (chnlFrontParamInfo == null || chnlFrontParamInfo.getChnlPayInfo() == null) {
                throw new RuntimeException("解析二维码信息失败");
            }

            // 返回二维码链接
            return chnlFrontParamInfo.getChnlPayInfo();
        } catch (Exception e) {
            // 统一异常处理，封装错误信息
            throw new RuntimeException("获取充值二维码失败：" + e.getMessage(), e);
        }

    }

    /**
     * 为小程序个人中心用户信息赋值
     * @param userId
     * @return
     */
    @Override
    public JSONObject queryShopUserByUserId(String userId) {
        CmShopUser user = this.getById(userId);
        if (oConvertUtils.isEmpty(user)) {
            return new JSONObject();
        }
        //个人中心对象
        CmShopUserVo userVo = new CmShopUserVo();
        BeanUtils.copyProperties(user, userVo);
        String gradeId = user.getGradeId();
        //查询会员等级名称
        Map<String, String> userGradeMap = userGradeService.getUserGradeMap();
        String gradeName = userGradeMap.get(gradeId);
        userVo.setGradeName(gradeName);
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
