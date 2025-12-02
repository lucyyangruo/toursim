package org.jeecg.shop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.*;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.exterior.vo.ChnlFrontParamInfo;
import org.jeecg.exterior.vo.CmRechargeRequestVo;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.mapper.CmShopUserMapper;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.CmShopUserVo;
import org.jeecg.shop.vo.ShopUserParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Service
@Slf4j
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
    private IShopBaseAPI shopBaseAPI;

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
    @Transactional(rollbackFor = Exception.class)
    public Boolean rechargeResultHandle(String messageBody) {
        log.info(messageBody);
        // 解析充值成功的参数
        JSONObject param = JSON.parseObject(messageBody);
        JSONObject bizData = param.getJSONObject("bizData");
        RechargeNotifyBizVO rechargeNotifyBizVO = JSON.parseObject(bizData.toJSONString(), RechargeNotifyBizVO.class);
        String channelParamInfoStr = rechargeNotifyBizVO.getChannelParamInfo();
        ChannelParamInfoVO channelInfo = JSON.parseObject(channelParamInfoStr, ChannelParamInfoVO.class);
        rechargeNotifyBizVO.setChannelInfo(channelInfo);
        // 判断充值是否成功（双重校验：业务结果+渠道交易状态）
        boolean isSuccess = "1".equals(rechargeNotifyBizVO.getResult()) && "0000".equals(channelInfo.getTrxStatus());
        if (isSuccess) {
            try {
                // 转换充值金额（分 -> 元） orderAmount 是 String 类型，需先转 Long（
                long orderAmount = Long.parseLong(rechargeNotifyBizVO.getOrderAmount());
                BigDecimal moneyInYuan = BigDecimal.valueOf(orderAmount)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.UNNECESSARY);

                //获取支付相关信息
                String chnlTrxid = channelInfo.getChnlTrxid();
                String payAcctNo = channelInfo.getPayAcctNo();
                String userId = rechargeNotifyBizVO.getSignNum(); // 用户ID

                //计算赠送积分
                //获取积分配置
            Result<JSONObject> result = shopBaseAPI.getSetting();
            if (!result.isSuccess() || result.getResult() == null) {
                log.error("获取积分配置失败");
                throw new RuntimeException("获取积分配置失败");
            }
            JSONObject setting = result.getResult();
            PointsVo pointsVo = setting.toJavaObject(PointsVo.class);
            //根据积分配置计算获取的积分
            int points = 0;
            if (pointsVo != null && Boolean.TRUE.equals(pointsVo.getIsRechargePoint())) {
                Integer rechargeRatio = pointsVo.getRechargeRatio();
                if (rechargeRatio != null && rechargeRatio > 0) {
                    // 积分 = 充值金额(元) * 积分比例
                    // 百分比转换：比例值 / 100 → 实际比例（如100 → 1.0，50 → 0.5）
                    BigDecimal ratio = new BigDecimal(rechargeRatio).divide(new BigDecimal(100));
                    points = moneyInYuan.multiply(ratio).setScale(0, RoundingMode.FLOOR).intValue();
                }
            }

                //保存余额变动记录
                ShopUserBalance balanceRecord = new ShopUserBalance();
                balanceRecord.setScene(10); // 场景：用户充值
                balanceRecord.setUserId(userId);
                balanceRecord.setMoney(moneyInYuan); // 正值表示增加
                balanceRecord.setDescription(String.format(
                        "用户充值：%s元，微信交易单号：%s，微信openId：%s",
                        moneyInYuan, chnlTrxid, payAcctNo
                ));
                balanceRecord.setDelFlag(CommonConstant.DEL_FLAG_0);
                if (!userBalanceService.save(balanceRecord)) {
                    log.error("保存余额变动记录失败");
                    throw new RuntimeException("保存余额变动记录失败");
                }

                // 保存积分变动记录（如有积分）
                if (points > 0) {
                    ShopUserPoints pointsRecord = new ShopUserPoints();
                    pointsRecord.setUserId(userId);
                    pointsRecord.setScene(10); // 场景：用户充值
                    pointsRecord.setValue(points); // 正值表示增加
                    pointsRecord.setDescription(String.format("充值赠送积分：%s分", points));
                    pointsRecord.setDelFlag(CommonConstant.DEL_FLAG_0);
                    if (!userPointsService.save(pointsRecord)) {
                        log.error("保存积分变动记录失败");
                        throw new RuntimeException("保存积分变动记录失败");
                    }
                }

                // 更新用户表余额和积分 修改用户会员类型 只要充值就是平台会员
                CmShopUser user = getById(userId);
                if (user == null) {
                    log.error("用户不存在，userId：{}", userId);
                    throw new RuntimeException("用户不存在，userId：" + userId);
                }

                String currentGradeId = user.getGradeId();
                // 判断gradeId是否等于1 如果等于1就修改为平台会员 平台会员的gradeId 是3
                if (StringUtils.equals(currentGradeId,"1")) {
                    user.setGradeId("3"); // 平台会员gradeId=3
                    log.info("用户会员类型更新：userId={}，原gradeId={}，新gradeId=3（平台会员）",
                            userId, currentGradeId);
                } else {
                    log.info("用户已是平台会员或其他等级，无需更新：userId={}，当前gradeId={}",
                            userId, currentGradeId);
                }


                // 更新余额（累加）
                BigDecimal newBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
                newBalance = newBalance.add(moneyInYuan);
                user.setBalance(newBalance);

                // 更新积分（累加，使用rechargePoints字段）
                int newPoints = user.getRechargePoints() != null ? user.getRechargePoints() : 0;
                newPoints += points;
                user.setRechargePoints(newPoints);

                if (!updateById(user)) {
                    log.error("更新用户信息失败");
                    throw new RuntimeException("更新用户信息失败");
                }

                log.info("充值结果处理成功，userId：{}，充值金额：{}元，赠送积分：{}分，会员等级Id：{}",
                        userId, moneyInYuan, points, currentGradeId);
                return true;

            } catch (Exception e) {
                log.error("充值结果处理异常", e);
                throw new RuntimeException("充值结果处理异常：" + e.getMessage(), e);
            }
        } else {
            String errorMsg = String.format(
                    "充值失败，result：%s，trxStatus：%s，SignNum：%s",
                    rechargeNotifyBizVO.getResult(),
                    channelInfo.getTrxStatus(),
                    rechargeNotifyBizVO.getSignNum()
            );
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }


    /**
     * 判断用户余额是否足够支付
     * @param param
     * @return
     */
    @Override
    public Boolean prepaidCardsPay(CmGuaranteeConsumeParam param) {
        List<JSONObject> receiverList = param.getReceiverList();
        //拿到收款人列表后需要计算核销的总金额
        Long totalAmount = 0L;
        for (JSONObject jsonObject : receiverList) {
            Object amount = jsonObject.get("amount");
            totalAmount += (Long) amount;
        }
        //获取当前登录用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        //根据id查询当前用户的账户信息
        String userId = sysUser.getId();
        CmShopUser user = this.getById(userId);
        //获取用户的余额  单位 元
        BigDecimal balance = user.getBalance();
        //将用户的余额转换为 分和核销的 总金额进行比较 如果足够支付返回true 如果不够支付 提示用户余额不足
        Long balanceInFen = balance.multiply(new BigDecimal("100"))
                .setScale(0, BigDecimal.ROUND_UNNECESSARY)
                .longValue();

        if (balanceInFen >= totalAmount) {
            // 余额充足
            return true;
        } else {
            // 余额不足，抛出自定义业务异常（含明确的金额提示）
            BigDecimal needPay = new BigDecimal(totalAmount).divide(new BigDecimal("100"));
            log.info("用户余额不足，当前余额：" + balance + "元，需支付核销金额：" + needPay + "元");
            return false;
        }

    }

    /*
    构建通联支付KA客户版充值相关参数 参考文档 https://prodoc.allinpay.com/doc/1516/
     */
    @Override
    public CmRechargeRequestParam buildRechargeRequestParams(RechargeInfoVo rechargeInfoVo) {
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
        //支付金额
        requestParam.setPayAmount(amountInFen);
        //营销金额
        requestParam.setPromotionAmount(0L);
        // 是否处理渠道手续费：0=不处理（仅对账户类型09有效，此处为01可不处理）
        requestParam.setIsHandleChannelFee("0");
        // 商品名称：快捷支付/H5收银台等场景必填
        requestParam.setGoodsName("会员账户充值");
        // 商品描述：补充说明充值用途
        requestParam.setGoodsDesc("平台会员账户充值，可用于购买平台商品");
        // 支付模式配置 微信小程序支付（字符串形式的JSON）
        JSONObject payMode = new JSONObject();
        //微信正扫
        //        payMode.put("SCAN_WEIXIN","");
        // 构建参数Map
        Map<String, Object> wechatParams = new HashMap<>();
        //获取当前登录用户
        CmShopUser user = this.getById(sysUser.getId());
        wechatParams.put("acct", user.getOpenId());
        wechatParams.put("limitPay","no_credit");
        // 转换为JSON字符串
        String wechatJson = new JSONObject(wechatParams).toString();
        // 放入支付模式
        payMode.put("WECHATPAY_MINIPROGRAM", wechatJson);
        requestParam.setPayMode(payMode);
        return requestParam;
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
