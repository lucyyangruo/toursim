package org.jeecg.shop.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.FillRuleConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.*;
import org.jeecg.shop.mapper.CmLiveOrdersMapper;
import org.jeecg.shop.service.*;
import org.jeecg.shop.utils.PayUtils;
import org.jeecg.shop.utils.SettingUtils;
import org.jeecg.shop.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单信息
 * @author hanbin
 * @date 2024/9/20 14:49
 */
@Service
public class CmLiveOrdersServiceImpl extends ServiceImpl<CmLiveOrdersMapper, CmLiveOrders> implements ICmLiveOrdersService {

    @Autowired
    private ICmShopUserAddressService cmShopUserAddressService;
    @Autowired
    private ICmLiveServeService cmLiveServeService;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Autowired
    private ICmShopCouponService cmShopCouponService;
    @Autowired
    private ICmShopAppService cmShopAppService;
    @Resource
    private ISysBaseAPI sysBaseApi;
    @Autowired
    private PayUtils payUtils;
    @Autowired
    private CmLiveOrdersMapper cmLiveOrdersMapper;
    @Autowired
    private ICmLiveOrdersServeService cmLiveOrdersServeService;
    @Autowired
    private ICmLiveServeItemService cmLiveServeItemService;
    @Autowired
    private ICmShopUserCouponService userCouponService;
    @Autowired
    private SettingUtils settingUtils;

    @Override
    public IPage<CmLiveOrders> pageList(Page<CmLiveOrders> page, String shopSupplierId) {
        return cmLiveOrdersMapper.getPageList(page, shopSupplierId);
    }

    @Override
    public String placeOrder(PlaceOrderVo placeOrderVo) {
        // 1.数据校验
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 校验服务地址
        CmShopUserAddress address = cmShopUserAddressService.getById(placeOrderVo.getAddressBookId());
        if (address == null) {
            throw new JeecgBootException("预约地址异常，无法下单");
        }
        CmLiveServe liveServe = cmLiveServeService.getServiceInfoById(placeOrderVo.getServeId());
        //服务下架不可下单
        if (liveServe == null || !"2".equals(liveServe.getSaleStatus())) {
            throw new JeecgBootException("服务不可用");
        }
        // 2.下单前数据准备
        CmLiveOrders liveOrders = new CmLiveOrders();
        Result result = sysBaseApi.executeByRuleCode(FillRuleConstant.ORDER_NUM, new JSONObject());
        // id 订单编号
        liveOrders.setOrderNo(result.getResult().toString());
        // userId
        liveOrders.setUserId(sysUser.getId());
        liveOrders.setContactsName(sysUser.getUsername());
        liveOrders.setContactsPhone(sysUser.getPhone());
        // 订单状态
        liveOrders.setOrdersStatus(OrderStatusEnum.NO_PAY.getStatus());
        // 支付状态，暂不支持，初始化一个空状态
        liveOrders.setPayStatus(OrderPayStatusEnum.LIVE_PAY_STATUS_DZF.getStatus());
        // 服务时间
        liveOrders.setServeStartTime(placeOrderVo.getServeStartTime());
        // 购买数量
        liveOrders.setPurNum(placeOrderVo.getPurNum());
        // 服务地址
        liveOrders.setServeAddress(address.getDetail());
        // 联系人
        liveOrders.setContactsName(address.getName());
        liveOrders.setContactsPhone(address.getPhone());
        //服务类型信息
        liveOrders.setServeTypeId(liveServe.getServiceTypeId());
        liveOrders.setServeTypeName(liveServe.getServiceTypeName());
        // 服务id
        liveOrders.setServeId(placeOrderVo.getServeId());
        // 服务项id
        liveOrders.setServeItemId(liveServe.getServeItemId());
        liveOrders.setServeItemName(liveServe.getServeItemName());
        liveOrders.setServeItemImg(liveServe.getServeItemImg());
        liveOrders.setUnit(liveServe.getUnit());
        // 价格
        liveOrders.setPrice(liveServe.getPrice());
        // 计算
        // 订单总金额 价格 * 购买数量
        liveOrders.setTotalAmount(liveOrders.getPrice().multiply(new BigDecimal(liveOrders.getPurNum())));
        // 优惠金额 当前默认0
        liveOrders.setDiscountAmount(BigDecimal.ZERO);
        // 实付金额 订单总金额 - 优惠金额
        liveOrders.setRealPayAmount(liveOrders.getTotalAmount().subtract(liveOrders.getDiscountAmount()));
        // 设置订单支付截止日期
        com.alibaba.fastjson.JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        TradeVo tradeVo = com.alibaba.fastjson.JSONObject.toJavaObject(vo, TradeVo.class);
        int closeDays = tradeVo.getCloseDays();
        //自动关闭时间类型,1=天,2=小时,3=分钟
        int closeType = tradeVo.getCloseType();
        if (closeDays != 0) {
            if(closeType == 1){
                liveOrders.setPayEndTime(DateUtil.offsetDay(new Date(), closeDays).toString());
            }else if(closeType == 2){
                liveOrders.setPayEndTime(DateUtil.offsetHour(new Date(), closeDays).toString());
            }else if(closeType == 3){
                liveOrders.setPayEndTime(DateUtil.offsetMinute(new Date(), closeDays).toString());
            }
        }
        // 使用优惠券下单
        if (ObjectUtils.isNotNull(placeOrderVo.getCouponId())) {
            // 使用优惠券
            addWithCoupon(liveOrders, placeOrderVo.getCouponId(),sysUser.getId());
        } else {
            // 无优惠券下单
            save(liveOrders);
        }
        log.debug(liveOrders.toString());
        return liveOrders.getId();
    }

    /**
     * 服务下单前操作
     * @param placeOrderVo
     * @return
     */
    @Override
    public JSONObject toPlaceOrder(PlaceOrderVo placeOrderVo) {
        JSONObject jo = new JSONObject();
        // 1.数据校验
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmLiveServe liveServe = cmLiveServeService.getServiceInfoById(placeOrderVo.getServeId());
        //服务下架不可下单
        if (liveServe == null || !"2".equals(liveServe.getSaleStatus())) {
            throw new JeecgBootException("服务不可用");
        }
        // 2.下单前数据准备
        CmLiveOrders liveOrders = new CmLiveOrders();
        Result result = sysBaseApi.executeByRuleCode(FillRuleConstant.ORDER_NUM, new JSONObject());
        // id 订单编号
        liveOrders.setOrderNo(result.getResult().toString());
        // userId
        liveOrders.setUserId(sysUser.getId());
        liveOrders.setContactsName(sysUser.getUsername());
        liveOrders.setContactsPhone(sysUser.getPhone());
        // 订单状态
        liveOrders.setOrdersStatus(OrderStatusEnum.NO_PAY.getStatus());
        // 支付状态，暂不支持，初始化一个空状态
        liveOrders.setPayStatus(OrderPayStatusEnum.LIVE_PAY_STATUS_DZF.getStatus());
        // 服务时间
        liveOrders.setServeStartTime(placeOrderVo.getServeStartTime());
        // 购买数量
        liveOrders.setPurNum(placeOrderVo.getPurNum());
        //服务类型信息
        liveOrders.setServeTypeId(liveServe.getServiceTypeId());
        liveOrders.setServeTypeName(liveServe.getServiceTypeName());
        // 服务id
        liveOrders.setServeId(placeOrderVo.getServeId());
        // 服务项id
        liveOrders.setServeItemId(liveServe.getServeItemId());
        liveOrders.setServeItemName(liveServe.getServeItemName());
        liveOrders.setServeItemImg(liveServe.getServeItemImg());
        liveOrders.setUnit(liveServe.getUnit());
        // 价格
        liveOrders.setPrice(liveServe.getPrice());
        // 计算
        // 订单总金额 价格 * 购买数量
        liveOrders.setTotalAmount(liveOrders.getPrice().multiply(new BigDecimal(liveOrders.getPurNum())));
        // 优惠金额 当前默认0
        liveOrders.setDiscountAmount(BigDecimal.ZERO);
        // 实付金额 订单总金额 - 优惠金额
        liveOrders.setRealPayAmount(liveOrders.getTotalAmount().subtract(liveOrders.getDiscountAmount()));
        List<UserCouponVo> couponList = new ArrayList<>();
        // 使用优惠券
        CmShopCoupon shopCoupon = cmShopCouponService.getById(placeOrderVo.getCouponId());
        if (ObjectUtils.isNotNull(shopCoupon)) {
            //优惠金额
            BigDecimal amount = new BigDecimal(0);
            //满减券
            if(CouponEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getCouponType())){
                //校验是否满足优惠券最低消费
                if(liveOrders.getTotalAmount().compareTo(shopCoupon.getMinPrice()) >= 0){
                    amount = shopCoupon.getReducePrice();
                }
            }else if(CouponEnum.DIS_COUNT.getCode().equals(shopCoupon.getCouponType())){
                amount = liveOrders.getTotalAmount().subtract(liveOrders.getTotalAmount().multiply(new BigDecimal(shopCoupon.getDiscount()/100)));
            }
            // 设置优惠金额
            liveOrders.setDiscountAmount(amount);
            // 计算实付金额
            BigDecimal realPayAmount = liveOrders.getTotalAmount().subtract(liveOrders.getDiscountAmount());
            liveOrders.setRealPayAmount(realPayAmount);
        }
        List<CmLiveOrders> list = new ArrayList<>();
        list.add(liveOrders);
        // 当前用户可用的优惠券列表
        couponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                        .eq(CmShopUserCoupon::getUserId, sysUser.getId())
                        .eq(CmShopUserCoupon::getIsUse, ShopConstant.IS_USE_WSY)
                        .eq(CmShopUserCoupon::getIsExpire,ShopConstant.IS_EXPIRE_WGQ)
                        .eq(CmShopUserCoupon::getCouponCategory,ShopConstant.COUPON_CATEGORY_FWJ)
                        .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0))
                .stream().map(userCoupon->{
                    UserCouponVo userCouponVo = new UserCouponVo();
                    BeanUtils.copyProperties(userCoupon,userCouponVo);
                    userCouponVo.setUserCouponId(userCoupon.getId());
                    CmShopCoupon coupon = cmShopCouponService.getById(userCouponVo.getCouponId());
                    if (oConvertUtils.isNotEmpty(coupon)){
                        userCouponVo.setProductIds(coupon.getProductIds());
                    }
                    return userCouponVo;
                }).collect(Collectors.toList());
        for (int i = couponList.size() - 1; i >= 0; i--) {
            if(!this.checkCouponCanUse(couponList.get(i),list)){
                couponList.remove(i);
            }
        }
        jo.put("orderData", liveOrders);
        jo.put("couponList", couponList);
        return jo;
    }

    /**
     * 检查优惠券是否可以使用
     */
    private boolean checkCouponCanUse(UserCouponVo coupon,List<CmLiveOrders> liveOrderList) {
        //满减券有效天数内
        CmShopCoupon cmShopCoupon = cmShopCouponService.getById(coupon.getCouponId());
        if (ShopConstant.COUPON_TYPE_JMJ.equals(coupon.getCouponType())){
            // 领取后生效的有效天数
            Integer expireDay = cmShopCoupon.getExpireDay();
            // 用户领取时间
            Date createTime = coupon.getCreateTime();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(createTime);
            calendar.add(Calendar.DAY_OF_YEAR, expireDay);
            // 获取优惠券过期时间
            Date expireTime = calendar.getTime();
            if (new Date().after(expireTime)) {
                return false;
            }
        } else if (ShopConstant.COUPON_TYPE_ZKJ.equals(coupon.getCouponType())){
            //折扣券有效期范围内
            String startTimeStr = cmShopCoupon.getStartTime();
            String endTimeStr = cmShopCoupon.getEndTime();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startTime = null;
            Date endTime = null;
            try {
                if (startTimeStr != null && !startTimeStr.isEmpty()) {
                    startTime = sdf.parse(startTimeStr);
                }
                if (endTimeStr != null && !endTimeStr.isEmpty()) {
                    endTime = sdf.parse(endTimeStr);
                }
            } catch (ParseException e) {
                e.printStackTrace();
                return false;
            }
            if (startTime != null && startTime.after(new Date())) {
                return false;
            }
            if (endTime != null && endTime.before(new Date())) {
                return false;
            }
        }
        //是否满足最低消费金额
        for (CmLiveOrders lo:liveOrderList) {
            if (lo.getTotalAmount().compareTo(cmShopCoupon.getMinPrice()) < 0) {
                return false;
            }
        }
        // 是否限制商品使用
        if (ShopConstant.COUPON_APPLY_RANGE_PRODUCT.equals(coupon.getApplyRange())) {
            if (oConvertUtils.isNotEmpty(coupon.getProductIds())){
                List<String> productIds = Arrays.asList(coupon.getProductIds().split(","));
                for (CmLiveOrders product:liveOrderList) {
                    if(!productIds.contains(product.getId())){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * 订单支付
     * @param orderPayVo
     * @param user
     * @return Map<String,Object>
     * @author hanbin
     * @date 2024/9/20 15:47
     */
    @Override
    public Map<String, Object> orderPay(OrderPayVo orderPayVo, LoginUser user){
        Map<String, Object> result = new HashMap<>();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser shopUser = cmShopUserService.getById(sysUser.getId());
        // 是否多订单
        List<String> orderIds = Arrays.stream(orderPayVo.getOrderId().split(",")).map(String::toString).collect(Collectors.toList());
        // 在线支付金额
        BigDecimal onlineMoney = this.getTotalPayPrice(orderIds, orderPayVo, user);
        //生成用户支付订单号
        String tradeNo = geneOrderNo(sysUser.getId());
        // 初始化交易
        this.initOrderPay(orderIds, tradeNo);
        // 如果支付金额为0，则强制使用余额
        if (onlineMoney.compareTo(BigDecimal.ZERO) == 0) {
            orderPayVo.setUseBalance(true);
        }
        // 余额支付标记订单已支付
        if (orderPayVo.getUseBalance()) {
            onlineMoney = this.paymentByBalance(orderIds, shopUser, orderPayVo, onlineMoney, tradeNo);
        } else {
            if(orderIds.size() == 1){
                this.update(new LambdaUpdateWrapper<CmLiveOrders>().eq(CmLiveOrders::getId, orderIds.get(0))
                        .set(CmLiveOrders::getRealPayAmount, onlineMoney));
            }
        }
        Object payment = null;
        // 如果需要在线支付
        if (onlineMoney.compareTo(BigDecimal.ZERO) > 0) {
            try {
                int multiple = orderIds.size() > 1?1:0;
                // 微信支付
                if(OrderPayTypeEnum.WECHAT.getValue().equals(orderPayVo.getPayType())){
                    payment = payUtils.onPaymentByWechat(shopUser, tradeNo, onlineMoney,
                            orderPayVo.getPaySource(), result, OrderTypeEnum.MASTER.getValue(), multiple);
                    // 微信支付版本号
                    result.put("wxPayVersion", cmShopAppService.getById(shopUser.getAppId()).getWxPayKind());
                }else if(OrderPayTypeEnum.ALIPAY.getValue().equals(orderPayVo.getPayType())){
                    // 支付宝支付
                    payment = payUtils.onPaymentByAlipay(shopUser, tradeNo, onlineMoney,
                            orderPayVo.getPaySource(),
                            OrderTypeEnum.MASTER.getValue(), multiple);
                }
            } catch (Exception e) {
                log.error("支付异常：" + e.getMessage());
                throw new JeecgBootException("支付失败:"+e.getMessage());
            }
        }
        result.put("orderId", orderPayVo.getOrderId());
        result.put("payType", orderPayVo.getPayType());
        result.put("payment", payment);
        return result;
    }

    /**
     * 初始化交易
     * @return
     */
    private void initOrderPay(List<String> orderIds, String tradeNo) {
        if (orderIds.size() == 1) {
            CmLiveOrders liveOrders = new CmLiveOrders();
            liveOrders.setId(orderIds.get(0));
            liveOrders.setBalance(BigDecimal.ZERO);
            liveOrders.setRealPayAmount(BigDecimal.ZERO);
            // 重新生成交易号
            liveOrders.setTradingOrderNo(tradeNo);
            this.updateById(liveOrders);
        }
    }

    /**
     * 余额支付
     * @param orderIds
     * @param user
     * @param orderPayParam
     * @return
     */
    private BigDecimal paymentByBalance(List<String> orderIds, CmShopUser user, OrderPayVo orderPayParam,
                                        BigDecimal payPrice, String tradeNo) {
        if (user.getBalance().compareTo(payPrice) >= 0) {
            JSONObject attach = new JSONObject();
            if(orderIds.size() == 1){
                this.update(new LambdaUpdateWrapper<CmLiveOrders>().eq(CmLiveOrders::getId, orderIds.get(0))
                        .set(CmLiveOrders::getBalance, payPrice).set(CmLiveOrders::getRealPayAmount, payPrice));
                attach.put("multiple", 0);
            }else{
                attach.put("multiple", 1);
            }
            PayDataVo data = new PayDataVo();
            attach.put("paySource", orderPayParam.getPaySource());
            data.setAttach(attach);
            orderPayParam.setPayType(OrderPayTypeEnum.BALANCE.getValue());
            this.onPaySuccess(tradeNo,"0",OrderPayTypeEnum.BALANCE.getValue(),data);
            return BigDecimal.ZERO;
        } else {
            BigDecimal onlineMoney = payPrice.subtract(user.getBalance());
            if(orderIds.size() == 1) {
                this.update(new LambdaUpdateWrapper<CmLiveOrders>().eq(CmLiveOrders::getId, orderIds.get(0))
                        .set(CmLiveOrders::getBalance, user.getBalance())
                        .set(CmLiveOrders::getRealPayAmount, onlineMoney));
            }
            return onlineMoney;
        }
    }

    /**
     * 支付成功处理
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean onPaySuccess(String tradeNo, String payStatus, String payType, PayDataVo payData){
        // 单订单
        if("0".equals(payData.getAttach().getString("multiple"))){
            CmLiveOrders order = this.getPayDetail(tradeNo, payStatus);
            if (order != null) {
                CmLiveServeItem cmLiveServeItem = cmLiveServeItemService.getById(order.getServeItemId());
                order.setSupplierId(cmLiveServeItem.getSupplierId());
                this.paySuccess(order, payType, payData);
            }
        }else{
            // 多订单
            List<CmLiveOrders> orderList = list(new LambdaQueryWrapper<CmLiveOrders>()
                    .eq(CmLiveOrders::getTradingOrderNo, tradeNo)
                    .eq(CmLiveOrders::getPayStatus, "0"));
            List<String> orderIds = orderList.stream().map(CmLiveOrders::getId).collect(Collectors.toList());
            List<CmLiveOrders> ordersList = listByIds(orderIds);
            BigDecimal leftBalance = orderList.get(0).getBalance();
            for(CmLiveOrders order:ordersList){
                CmLiveServeItem cmLiveServeItem = cmLiveServeItemService.getById(order.getServeItemId());
                order.setSupplierId(cmLiveServeItem.getSupplierId());
                if ("0".equals(order.getPayStatus())) {
                    // 分配支付金额,大于等于支付金额
                    if(leftBalance.compareTo(order.getRealPayAmount()) >= 0){
                        leftBalance = leftBalance.subtract(order.getRealPayAmount());
                    }else{
                        // 剩余金额部分+线上支付部分
                        order.setRealPayAmount(order.getRealPayAmount().subtract(leftBalance));
                        leftBalance = BigDecimal.ZERO;
                    }
                    order.setBalance(leftBalance);
                    order.setTradingOrderNo(tradeNo);
                    this.paySuccess(order, payType, payData);
                }
            }
        }
        return true;
    }

    /**
     * 取消未支付的生活服务订单
     * @param id
     */
    @Override
    @Transactional
    public void cancelFzfOrder(String id) {
        CmLiveOrders orders = this.getById(id);
        if (oConvertUtils.isEmpty(orders)){
            throw new RuntimeException("订单不存在");
        }
        if (!ShopConstant.LIVE_ORDER_STATUS_DZF.equals(orders.getOrdersStatus())) {
            throw new RuntimeException("订单状态不允许取消");
        }
        //更新订单状态
        CmLiveOrders cmLiveOrders = new CmLiveOrders();
        cmLiveOrders.setId(orders.getId());
        cmLiveOrders.setOrdersStatus(OrderStatusEnum.CANCELED.getStatus());
        this.updateById(cmLiveOrders);
        // 回退用户优惠券
        if (oConvertUtils.isNotEmpty(orders.getCouponId())) {
            CmShopUserCoupon userCoupon = new CmShopUserCoupon();
            userCoupon.setIsUse(ShopConstant.IS_USE_WSY);
            userCouponService.update(userCoupon, new LambdaQueryWrapper<CmShopUserCoupon>()
                    .eq(CmShopUserCoupon::getCouponId, orders.getCouponId())
                    .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
        }

    }

    private void paySuccess(CmLiveOrders order, String payType, PayDataVo payData){
        // 更新订单状态
        this.updateOrderInfo(order, payType, payData);
        // 累积用户总消费金额
        this.setIncPayMoney(order.getUserId(), order.getRealPayAmount());
        // 记录订单支付信息
        this.updatePayInfo(order);
        // 生成服务单
        this.saveOrdersServe(order);
    }

    /**
     * 生成服务单
     * @param order
     * @return void
     * @author hanbin
     * @date 2024/9/27 11:42
     */
    private void saveOrdersServe(CmLiveOrders order){
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmLiveOrdersServe cmLiveOrdersServe = new CmLiveOrdersServe();
        cmLiveOrdersServe.setOrdersOriginType("2");
        cmLiveOrdersServe.setUserId(loginUser.getId());
        cmLiveOrdersServe.setServeItemId(order.getServeItemId());
        cmLiveOrdersServe.setServeStartTime(DateUtil.toLocalDateTime(order.getServeStartTime()));
        cmLiveOrdersServe.setOrdersId(order.getId());
        cmLiveOrdersServe.setServeStatus(ServeStatusEnum.NO_ALLOCATION.getStatus());
        cmLiveOrdersServe.setServeProviderId(order.getSupplierId());
        //默认机构分配
        cmLiveOrdersServe.setServeProviderType("3");
        cmLiveOrdersServe.setOrdersAmount(order.getTotalAmount());
        cmLiveOrdersServeService.save(cmLiveOrdersServe);
    }

    /**
     * 累计用户消费金额
     * @param userId
     * @param payPrice
     */
    private void setIncPayMoney(String userId, BigDecimal payPrice){
        cmShopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, userId)
                .setSql("`pay_money` = `pay_money` + " + payPrice));
    }

    /**
     * 记录支付信息
     */
    private void updatePayInfo(CmLiveOrders order){
        // 余额支付
        if(order.getBalance().compareTo(BigDecimal.ZERO) > 0){
            // 更新用户余额
            cmShopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId())
                    .setSql("`balance` = `balance` - " + order.getBalance()));
//            // 记录日志
//            UserBalanceLog log = new UserBalanceLog();
//            log.setUserId(order.getUserId());
//            log.setMoney(order.getBalance().negate());
//            log.setScene(BalanceLogEnum.CONSUME.getValue());
//            log.setDescription(String.format("用户消费：%s", order.getOrderNo()));
//            userBalanceLogService.save(log);
        }
    }

    /**
     * 更新订单记录
     */
    private void updateOrderInfo(CmLiveOrders order, String payType, PayDataVo payData)
    {
        // 整理订单信息
        String paySource = "";
        if (payData.getAttach() != null) {
            paySource = payData.getAttach().getString("paySource");
        }
        CmLiveOrders updateOrder = new CmLiveOrders();
        updateOrder.setId(order.getId());
        updateOrder.setPayStatus(OrderPayStatusEnum.LIVE_PAY_STATUS_YZF.getStatus());
        updateOrder.setPayTime(new Date());
        updateOrder.setTradingChannel(paySource);
        if (payType == OrderPayTypeEnum.WECHAT.getValue() || payType == OrderPayTypeEnum.ALIPAY.getValue()) {
            updateOrder.setTransactionId(payData.getTransaction_id());
        }
        // 更新订单状态
        updateById(updateOrder);
    }

    /**
     * 获取订单
     * @return
     */
    private CmLiveOrders getPayDetail(String tradeNo, String payStatus){
        LambdaQueryWrapper<CmLiveOrders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmLiveOrders::getTradingOrderNo, tradeNo);
        if(StringUtils.isNotEmpty(payStatus)){
            wrapper.eq(CmLiveOrders::getPayStatus, payStatus);
        }
        List<CmLiveOrders> orderList = list(wrapper);
        CmLiveOrders order = null;
        if(orderList.size() > 0){
            order = orderList.get(0);
        }
        return order;
    }

    /**
     * 生成订单号
     * @return
     */
    public static String geneOrderNo(String userId){

        String date = DateUtil.format(new Date(), "yyyyMMdd");

        Random random = new Random();

        int rannum = (int) (random.nextDouble() * (9999 - 1000 + 1)) + 1000;// 获取4位随机数

        //8位用户id
        int subStrLength = 8;
        int length = userId.length();
        String str;
        if (length >= subStrLength) {
            str = userId.substring(length - subStrLength, length);
        } else {
            str = String.format("%0" + subStrLength + "d", userId);
        }

        return date + str + rannum;// 当前时间 + 用户id + 随机数
    }

    /**
     * 获取订单金额
     * @param orderIds
     * @param orderPayVo
     * @param user
     * @return BigDecimal
     * @author hanbin
     * @date 2024/9/20 15:50
     */
    private BigDecimal getTotalPayPrice(List<String> orderIds, OrderPayVo orderPayVo, LoginUser user){
        BigDecimal payPrice = BigDecimal.ZERO;
        for(String orderId:orderIds){
            CmLiveOrders order = this.getUserOrderDetail(orderId, user.getId());
            // 判断订单状态
            if (!OrderStatusEnum.NO_PAY.getStatus().equals(order.getOrdersStatus())
                    ||  !OrderPayStatusEnum.LIVE_PAY_STATUS_DZF.getStatus().equals(order.getPayStatus())) {
                throw new JeecgBootException("很抱歉，当前订单不合法，无法支付");
            }
            // 检查是否可以支付
            CmLiveOrders liveOrders = getById(orderId);
            CmLiveServe liveServe = cmLiveServeService.getById(liveOrders.getServeId());
            // 判断商品是否下架
            if (!"2".equals(liveServe.getSaleStatus())) {
                throw new JeecgBootException(String.format("很抱歉，服务 [%s] 已下架", liveOrders.getServeItemName()));
            }
            payPrice = payPrice.add(order.getRealPayAmount());
        }
        return payPrice;
    }

    /**
     * 用户订单信息
     * @param orderId
     * @param userId
     * @return
     */
    public CmLiveOrders getUserOrderDetail(String orderId, String userId) {
        CmLiveOrders order = this.getOne(new LambdaQueryWrapper<CmLiveOrders>().eq(CmLiveOrders::getId, orderId)
                .eq(CmLiveOrders::getUserId, userId));
        if (order == null) {
            throw new RuntimeException("用户订单信息不存在");
        }
        return order;
    }

    /**
     * 使用优惠券
     * @param liveOrders
     * @param couponId
     */
    @Transactional
    public void addWithCoupon(CmLiveOrders liveOrders, String couponId,String userId) {
        //优惠券核销
        CmShopCoupon shopCoupon = cmShopCouponService.getById(couponId);
        //优惠金额
        BigDecimal amount = new BigDecimal(0);
        //满减券
        if(CouponEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getCouponType())){
            //校验是否满足优惠券最低消费
            if(liveOrders.getTotalAmount().compareTo(shopCoupon.getMinPrice()) >= 0){
                amount = shopCoupon.getReducePrice();
            }
        }else if(CouponEnum.DIS_COUNT.getCode().equals(shopCoupon.getCouponType())){
            amount = liveOrders.getTotalAmount().subtract(liveOrders.getTotalAmount().multiply(new BigDecimal(shopCoupon.getDiscount()/100)));
        }
        // 设置优惠金额
        liveOrders.setDiscountAmount(amount);
        liveOrders.setCouponId(couponId);
        // 计算实付金额
        BigDecimal realPayAmount = liveOrders.getTotalAmount().subtract(liveOrders.getDiscountAmount());
        liveOrders.setRealPayAmount(realPayAmount);
        // 设置优惠券使用状态
        CmShopUserCoupon userCoupon = new CmShopUserCoupon();
        userCoupon.setCouponId(couponId);
        userCoupon.setIsUse(ShopConstant.IS_USE_YSY);
        userCouponService.update(userCoupon, new LambdaQueryWrapper<CmShopUserCoupon>()
                .eq(CmShopUserCoupon::getUserId, userId).eq(CmShopUserCoupon::getCouponId,couponId));
        //保存订单
        save(liveOrders);
    }
}
