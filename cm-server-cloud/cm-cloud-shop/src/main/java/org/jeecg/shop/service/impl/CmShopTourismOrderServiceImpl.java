package org.jeecg.shop.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderPayTypeEnum;
import org.jeecg.shop.enums.OrderSourceEnum;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.CmShopTourismOrderMapper;
import org.jeecg.shop.mapper.CmTourismTravelerMapper;
import org.jeecg.shop.service.*;
import org.jeecg.shop.utils.OrderUtils;
import org.jeecg.shop.utils.PayUtils;
import org.jeecg.shop.utils.PointsDeductUtils;
import org.jeecg.shop.utils.SettingUtils;
import org.jeecg.shop.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class CmShopTourismOrderServiceImpl extends ServiceImpl<CmShopTourismOrderMapper, CmShopTourismOrder> implements ICmShopTourismOrderService {

    @Autowired
    private ICmShopTourismProductService productService;
    @Autowired
    private SettingUtils settingUtils;
    @Autowired
    private ICmShopUserService userService;
    @Autowired
    private IShopUserGradeService shopUserGradeService;
    @Autowired
    private ICmShopUserCouponService userCouponService;
    @Autowired
    private IShopUserPointsService userPointsService;
    @Autowired
    private ICmShopOrderTourismProductService orderTourismProductService;
    @Autowired
    private ICmShopUserService shopUserService;
    @Autowired
    private PayUtils payUtils;
    @Autowired
    private ICmShopAppService shopAppService;
    @Autowired
    private ICmShopCouponService couponService;
    @Autowired
    private CmTourismTravelerMapper tourismTravelerMapper;

    @Override
    @Transactional
    public List<String> saveShopTourismOrder(JSONObject jsonObject) {
        TourismParam tourismParam = JSON.parseObject(jsonObject.toJSONString(), TourismParam.class);
        List<SupplierBuyVo> supplierData = productService.queryOrderProductListByNow(tourismParam);
        if (CollectionUtils.isEmpty(tourismParam.getTravelerList())){
            throw new RuntimeException("出行人信息为空");
        }
        return createOrder(supplierData, tourismParam);
    }

    @Override
    public IPage<CmShopTourismOrder> queryPageList(Page<CmShopTourismOrder> page, QueryWrapper<CmShopTourismOrder> queryWrapper) {
        Page<CmShopTourismOrder> result = page(page, queryWrapper);
        List<CmShopTourismOrder> tourismOrderList = result.getRecords();
        if (!CollectionUtils.isEmpty(tourismOrderList)){
            for (CmShopTourismOrder tourismOrder : tourismOrderList) {
                CmShopOrderTourismProduct orderTourismProduct = orderTourismProductService.getOne(new LambdaQueryWrapper<CmShopOrderTourismProduct>().eq(CmShopOrderTourismProduct::getOrderId, tourismOrder.getId()).eq(CmShopOrderTourismProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
                CmShopUser shopUser = userService.getById(tourismOrder.getUserId());
                if (oConvertUtils.isNotEmpty(orderTourismProduct)){
                    tourismOrder.setOrderTourismProduct(orderTourismProduct);
                }
                if (oConvertUtils.isNotEmpty(shopUser)){
                    tourismOrder.setNickName(shopUser.getNickname());
                }
            }
        }
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> shopTourismOrderPay(OrderPayVo orderPayVo, LoginUser sysUser) {
        Map<String, Object> result = new HashMap<>();
        CmShopUser shopUser = shopUserService.getById(sysUser.getId());
        // 是否多订单
        List<String> orderIds = Arrays.stream(orderPayVo.getOrderId().split(",")).map(String::toString).collect(Collectors.toList());
        // 在线支付金额
        BigDecimal onlineMoney = queryTotalPayPrice(orderIds, orderPayVo, sysUser);
        //生成用户支付订单号
        String tradeNo = OrderUtils.geneOrderNo(sysUser.getId());
        // 初始化交易
        initOrderPay(orderIds, tradeNo);
        // 如果支付金额为0，则强制使用余额
        if (onlineMoney.compareTo(BigDecimal.ZERO) == 0) {
            orderPayVo.setUseBalance(true);
        }
        // 余额支付标记订单已支付
        if (orderPayVo.getUseBalance()) {
            onlineMoney = paymentByBalance(orderIds, shopUser, orderPayVo, onlineMoney, tradeNo);
        } else {
            if(orderIds.size() == 1){
                update(new LambdaUpdateWrapper<CmShopTourismOrder>().eq(CmShopTourismOrder::getId, orderIds.get(0)).set(CmShopTourismOrder::getPayPrice, onlineMoney));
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
                    result.put("wxPayVersion", shopAppService.getById(shopUser.getAppId()).getWxPayKind());
                }else if(OrderPayTypeEnum.ALIPAY.getValue().equals(orderPayVo.getPayType())){
                    // 支付宝支付
                    payment = payUtils.onPaymentByAlipay(shopUser, tradeNo, onlineMoney,
                            orderPayVo.getPaySource(),
                            OrderTypeEnum.MASTER.getValue(), multiple);
                }
            } catch (Exception e) {
                log.error("支付异常：" + e.getMessage());
                throw new RuntimeException("支付失败:"+e.getMessage());
            }
        }
        result.put("orderId", orderPayVo.getOrderId());
        result.put("payType", orderPayVo.getPayType());
        result.put("payment", payment);
        return result;
    }

    @Override
    public JSONObject settlement(List<SupplierBuyVo> supplierData, TourismParam tourismParam) {
        JSONObject result = new JSONObject();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 总数据
        Integer orderTotalNum = 0;
        BigDecimal orderTotalPrice = BigDecimal.ZERO;
        BigDecimal orderPayPrice = BigDecimal.ZERO;
        BigDecimal totalPointsMoney = BigDecimal.ZERO;
        BigDecimal orderRrice = BigDecimal.ZERO;
        Integer orderTotalPointsBonus = 0;
        Integer totalPoints = 0;
        OrderSource orderSource = new OrderSource();
        List<String> orderIdList = new ArrayList<>();

        //积分设置
        JSONObject jfVo = settingUtils.getSetting(SettingEnum.POINTS.getKey(), 0);
        //是否允许使用积分抵扣
        CommonOrderData commonOrderData = new CommonOrderData();
        if(ShopConstant.IS_SHOP_DISCOUNT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))){
            commonOrderData.setIsAllowPoints(true);
        }else {
            commonOrderData.setIsAllowPoints(false);
        }
        // 是否使用积分抵扣
        commonOrderData.setIsUsePoints(tourismParam.getIsUsePoints());
        CmShopUser shopUser = userService.getById(user.getId());

        if (oConvertUtils.isEmpty(shopUser)){
            throw new RuntimeException("用户不存在");
        }

        List<UserCouponVo> couponList = new ArrayList<>();
        // 供应商
        for(SupplierBuyVo supplier:supplierData){
            // 订单数据
            OrderData orderData = new OrderData();
            orderData.setIsAllowPoints(true);
            // 是否使用积分抵扣
            orderData.setIsUsePoints(tourismParam.getIsUsePoints());
            supplier.setOrderData(orderData);
            // 只有主订单才有下面优惠
            orderSource = new OrderSource();
            Integer totalNum = supplier.getProductList().stream().mapToInt(ProductBuyVo::getTotalNum).sum();
            orderTotalNum += totalNum;
            if (orderSource.getSource().intValue() == OrderSourceEnum.MASTER.getValue().intValue()) {
                // 设置订单商品会员折扣价
                setOrderGrade(supplier,shopUser);
                // 订单商品的总金额(不含优惠券折扣)
                supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                // 设置订单商品总金额(不含优惠折扣)
                supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            }

            // 当前用户可用的优惠券列表
            couponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getUserId, user.getId())
                            .eq(CmShopUserCoupon::getIsUse,ShopConstant.IS_USE_WSY)
                            .eq(CmShopUserCoupon::getIsExpire,ShopConstant.IS_EXPIRE_WGQ)
                            .eq(CmShopUserCoupon::getCouponCategory,ShopConstant.COUPON_CATEGORY_LYJ)
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().map(userCoupon->{
                        UserCouponVo userCouponVo = new UserCouponVo();
                        BeanUtils.copyProperties(userCoupon,userCouponVo);
                        userCouponVo.setUserCouponId(userCoupon.getId());
                        CmShopCoupon coupon = couponService.getById(userCouponVo.getCouponId());
                        if (oConvertUtils.isNotEmpty(coupon)){
                            userCouponVo.setProductIds(coupon.getProductIds());
                        }
                        return userCouponVo;
                    }).collect(Collectors.toList());
            for (int i = couponList.size() - 1; i >= 0; i--) {
                if(!this.checkCouponCanUse(couponList.get(i),supplier.getProductList())){
                    couponList.remove(i);
                }
            }
            // 计算优惠券抵扣
            this.setOrderCouponMoney(couponList, tourismParam.getCouponId(),commonOrderData,supplierData);
            // 计算订单商品的实际付款金额
            for(ProductBuyVo product:supplier.getProductList()){
                BigDecimal value = product.getTotalPrice();
                // 减去优惠券抵扣金额
                value = value.subtract(commonOrderData.getCouponMoney());
                product.setTotalPayPrice(value);
            }
            orderTotalPrice = orderTotalPrice.add(supplier.getOrderData().getOrderTotalPrice());
            // 订单金额(含优惠折扣)
            supplier.getOrderData().setOrderPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            // 订单实付款金额(订单金额 + 运费)
            supplier.getOrderData().setOrderPayPrice(supplier.getOrderData().getOrderPrice().add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
        }
        //最终价格
        com.alibaba.fastjson.JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(),0);
        StoreVo storeVo = com.alibaba.fastjson.JSONObject.parseObject(vo.toJSONString(), StoreVo.class);
        Integer sysPercent = storeVo.getCommissionRate();
        Integer supplierPercent = 100 - sysPercent;
        for(SupplierBuyVo supplier:supplierData){
            // 供应商结算金额，包括运费
            BigDecimal supplierMoney = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
            supplier.getOrderData().setSupplierMoney(supplierMoney.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
            // 平台分佣金额
            BigDecimal sysMoney = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(sysPercent)).divide(new BigDecimal(100));
            supplier.getOrderData().setSysMoney(sysMoney);
            for(ProductBuyVo product:supplier.getProductList()){
                product.setSupplierPrice(product.getTotalPayPrice().multiply(new BigDecimal(supplierPercent)).divide(new BigDecimal(100)));
                product.setSysMoney(product.getTotalPayPrice().multiply(new BigDecimal(sysPercent)).divide(new BigDecimal(100)));
            }
        }
        BigDecimal oPrice = BigDecimal.ZERO;
        BigDecimal price = BigDecimal.ZERO;
        for(SupplierBuyVo supplier:supplierData){
            price = price.add(supplier.getOrderData().getOrderPayPrice());
            oPrice = oPrice.add(supplier.getOrderData().getOrderPrice());
        }
        orderPayPrice = price;
        orderRrice = oPrice;
        // 计算完成后再计算积分可抵扣
        for(SupplierBuyVo supplier:supplierData){
            // 计算可用积分抵扣
            setOrderPoints(supplier,shopUser,jfVo);
            totalPointsMoney = totalPointsMoney.add(supplier.getOrderData().getPointsMoney());
            totalPoints = totalPoints + supplier.getOrderData().getPointsNum();
            // 再次计算订单最终金额
            supplier.getOrderData().setOrderPrice(orderRrice.subtract(totalPointsMoney));
            supplier.getOrderData().setOrderPayPrice(orderPayPrice.subtract(totalPointsMoney));
        }
        Boolean isUsePoints = commonOrderData.getIsUsePoints();
        if (oConvertUtils.isNotEmpty(isUsePoints)){
            if(isUsePoints){
                orderPayPrice = orderPayPrice.subtract(totalPointsMoney);
                orderRrice = orderRrice.subtract(totalPointsMoney);
            }
        }
        // 初始化商品积分赠送数量
        for(SupplierBuyVo supplier:supplierData) {
            for (ProductBuyVo product : supplier.getProductList()) {
                product.setPointsBonus(0);
            }
            supplier.getOrderData().setPointsBonus(0);
        }
        // 是否开启购物送积分
        if (ShopConstant.IS_SHOP_GIFT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_GIFT_Y_SETTING_KEY))){
            // 设置商品积分赠送数量/先计算总赠送，然后最后一个补余，订单积分赠送数量
            for(SupplierBuyVo supplier:supplierData) {
                Integer totalPointsBonus = supplier.getOrderData().getOrderPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue();
                supplier.getOrderData().setPointsBonus(totalPointsBonus);
                Integer tempPointsBonus = 0;
                long productCount = supplier.getProductList().stream().filter(product -> Objects.equals(product.getIsPointsGift(), "1")).count();
                long productIndex = 0;
                for (ProductBuyVo product : supplier.getProductList()) {
                    // 计算赠送积分数量
                    if (Objects.equals(product.getIsPointsGift(), "1")) {
                        // 最后一个
                        if (productIndex == productCount - 1) {
                            product.setPointsBonus(supplier.getOrderData().getPointsBonus() - tempPointsBonus);
                        } else {
                            product.setPointsBonus(product.getTotalPayPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue());
                            tempPointsBonus += product.getPointsBonus();
                        }
                        productIndex++;
                    }
                }
                orderTotalPointsBonus += tempPointsBonus;
            }
        }

        commonOrderData.setOrderTotalPrice(orderTotalPrice);
        commonOrderData.setOrderPayPrice(orderPayPrice);
        commonOrderData.setOrderPrice(orderRrice);
        commonOrderData.setPointsMoney(totalPointsMoney);
        commonOrderData.setPointsNum(totalPoints);
        commonOrderData.setPointsBonus(orderTotalPointsBonus);

        result.put("orderData", commonOrderData);
        result.put("supplierList", supplierData);
        result.put("couponList", couponList);
        return result;
    }

    /**
     * 检查优惠券是否可以使用
     */
    private boolean checkCouponCanUse(UserCouponVo coupon,List<ProductBuyVo> productList) {
        //满减券有效天数内
        CmShopCoupon cmShopCoupon = couponService.getById(coupon.getCouponId());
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
        for (ProductBuyVo product:productList) {
            if (product.getTotalPrice().compareTo(cmShopCoupon.getMinPrice()) < 0) {
                return false;
            }
        }
        // 0无限制
        if (ShopConstant.COUPON_FREE_LIMIT_ONE.equals(coupon.getFreeLimit())) {

        } else if (ShopConstant.COUPON_FREE_LIMIT_TWO.equals(coupon.getFreeLimit())) {
            //不可与等级优惠同时
            for (ProductBuyVo product:productList) {
                if (product.getIsUserGrade()) {
                    return false;
                }
            }
        } else if (ShopConstant.COUPON_FREE_LIMIT_THREE.equals(coupon.getFreeLimit())) {
            for (ProductBuyVo product:productList) {
                if (product.getIsUserGrade()) {
                    return false;
                }
            }
        }
        // 是否限制商品使用
        if (ShopConstant.COUPON_APPLY_RANGE_PRODUCT.equals(coupon.getApplyRange())) {
            if (oConvertUtils.isNotEmpty(coupon.getProductIds())){
                List<String> productIds = Arrays.asList(coupon.getProductIds().split(","));
                for (ProductBuyVo product:productList) {
                    if(!productIds.contains(product.getId())){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private List<String> createOrder(List<SupplierBuyVo> supplierData, TourismParam tourismParam) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 总数据
        Integer orderTotalNum = 0;
        BigDecimal orderTotalPrice = BigDecimal.ZERO;
        BigDecimal orderPayPrice = BigDecimal.ZERO;
        BigDecimal totalPointsMoney = BigDecimal.ZERO;
        Integer totalPoints = 0;
        Integer orderTotalPointsBonus = 0;
        BigDecimal orderRrice = BigDecimal.ZERO;
        OrderSource orderSource = new OrderSource();
        List<String> orderIdList = new ArrayList<>();

        //积分设置
        JSONObject jfVo = settingUtils.getSetting(SettingEnum.POINTS.getKey(), 0);
        //是否允许使用积分抵扣
        CommonOrderData commonOrderData = new CommonOrderData();
        if(ShopConstant.IS_SHOP_DISCOUNT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))){
            commonOrderData.setIsAllowPoints(true);
        }else {
            commonOrderData.setIsAllowPoints(false);
        }
        // 是否使用积分抵扣
        commonOrderData.setIsUsePoints(tourismParam.getIsUsePoints());
        CmShopUser shopUser = userService.getById(user.getId());

        List<UserCouponVo> couponList = new ArrayList<>();
        // 供应商
        for(SupplierBuyVo supplier:supplierData){
            // 订单数据
            OrderData orderData = new OrderData();
            orderData.setIsAllowPoints(true);
            // 是否使用积分抵扣
            orderData.setIsUsePoints(tourismParam.getIsUsePoints());
            supplier.setOrderData(orderData);
            // 只有主订单才有下面优惠
            orderSource = new OrderSource();
            Integer totalNum = supplier.getProductList().stream().mapToInt(ProductBuyVo::getTotalNum).sum();
            orderTotalNum += totalNum;
            if (orderSource.getSource().intValue() == OrderSourceEnum.MASTER.getValue().intValue()) {
                // 设置订单商品会员折扣价
                setOrderGrade(supplier,shopUser);
                // 订单商品的总金额(不含优惠券折扣)
                supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                // 设置订单商品总金额(不含优惠折扣)
                supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            }

            // 当前用户可用的优惠券列表
            couponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getUserId, user.getId())
                            .eq(CmShopUserCoupon::getCouponId, tourismParam.getCouponId())
                            .eq(CmShopUserCoupon::getIsUse,ShopConstant.IS_USE_WSY)
                            .eq(CmShopUserCoupon::getIsExpire,ShopConstant.IS_EXPIRE_WGQ)
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().map(userCoupon->{
                        UserCouponVo userCouponVo = new UserCouponVo();
                        BeanUtils.copyProperties(userCoupon,userCouponVo);
                        userCouponVo.setUserCouponId(userCoupon.getId());
                        return userCouponVo;
                    }).collect(Collectors.toList());
            // 计算优惠券抵扣
            this.setOrderCouponMoney(couponList, tourismParam.getCouponId(),commonOrderData,supplierData);
            // 计算订单商品的实际付款金额
            for(ProductBuyVo product:supplier.getProductList()){
                BigDecimal value = product.getTotalPrice();
                // 减去优惠券抵扣金额
                value = value.subtract(commonOrderData.getCouponMoney());
                product.setTotalPayPrice(value);
            }
            orderTotalPrice = orderTotalPrice.add(supplier.getOrderData().getOrderTotalPrice());
            // 订单金额(含优惠折扣)
            supplier.getOrderData().setOrderPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            // 订单实付款金额(订单金额 + 运费)
            supplier.getOrderData().setOrderPayPrice(supplier.getOrderData().getOrderPrice().add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
        }
        //最终价格
        com.alibaba.fastjson.JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(),0);
        StoreVo storeVo = com.alibaba.fastjson.JSONObject.parseObject(vo.toJSONString(), StoreVo.class);
        Integer sysPercent = storeVo.getCommissionRate();
        Integer supplierPercent = 100 - sysPercent;
        for(SupplierBuyVo supplier:supplierData){
            // 供应商结算金额，包括运费
            BigDecimal supplierMoney = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
            supplier.getOrderData().setSupplierMoney(supplierMoney.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
            // 平台分佣金额
            BigDecimal sysMoney = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(sysPercent)).divide(new BigDecimal(100));
            supplier.getOrderData().setSysMoney(sysMoney);
            for(ProductBuyVo product:supplier.getProductList()){
                product.setSupplierPrice(product.getTotalPayPrice().multiply(new BigDecimal(supplierPercent)).divide(new BigDecimal(100)));
                product.setSysMoney(product.getTotalPayPrice().multiply(new BigDecimal(sysPercent)).divide(new BigDecimal(100)));
            }
        }

        BigDecimal oPrice = BigDecimal.ZERO;
        BigDecimal price = BigDecimal.ZERO;
        for(SupplierBuyVo supplier:supplierData){
            price = price.add(supplier.getOrderData().getOrderPayPrice());
            oPrice = oPrice.add(supplier.getOrderData().getOrderPrice());
        }
        orderPayPrice = price;
        orderRrice = oPrice;
        // 计算完成后再计算积分可抵扣
        for(SupplierBuyVo supplier:supplierData){
            // 计算可用积分抵扣
            setOrderPoints(supplier,shopUser,jfVo);
            totalPointsMoney = totalPointsMoney.add(supplier.getOrderData().getPointsMoney());
            totalPoints = totalPoints + supplier.getOrderData().getPointsNum();
            // 再次计算订单最终金额
            supplier.getOrderData().setOrderPrice(orderRrice.subtract(totalPointsMoney));
            supplier.getOrderData().setOrderPayPrice(orderPayPrice.subtract(totalPointsMoney));

        }
        if(commonOrderData.getIsUsePoints()){
            orderPayPrice = orderPayPrice.subtract(totalPointsMoney);
            orderRrice = orderRrice.subtract(totalPointsMoney);
        }
        // 初始化商品积分赠送数量
        for(SupplierBuyVo supplier:supplierData) {
            for (ProductBuyVo product : supplier.getProductList()) {
                product.setPointsBonus(0);
            }
            supplier.getOrderData().setPointsBonus(0);
        }
        // 是否开启购物送积分
        if (ShopConstant.IS_SHOP_GIFT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_GIFT_Y_SETTING_KEY))){
            // 设置商品积分赠送数量/先计算总赠送，然后最后一个补余，订单积分赠送数量
            for(SupplierBuyVo supplier:supplierData) {
                Integer totalPointsBonus = supplier.getOrderData().getOrderPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue();
                supplier.getOrderData().setPointsBonus(totalPointsBonus);
                Integer tempPointsBonus = 0;
                long productCount = supplier.getProductList().stream().filter(product -> Objects.equals(product.getIsPointsGift(), "1")).count();
                long productIndex = 0;
                for (ProductBuyVo product : supplier.getProductList()) {
                    // 计算赠送积分数量
                    if (Objects.equals(product.getIsPointsGift(), "1")) {
                        // 最后一个
                        if (productIndex == productCount - 1) {
                            product.setPointsBonus(supplier.getOrderData().getPointsBonus() - tempPointsBonus);
                        } else {
                            product.setPointsBonus(product.getTotalPayPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue());
                            tempPointsBonus += product.getPointsBonus();
                        }
                        productIndex++;
                    }
                }
                orderTotalPointsBonus += tempPointsBonus;
            }
        }
        commonOrderData.setOrderTotalPrice(orderTotalPrice);
        commonOrderData.setOrderPayPrice(orderPayPrice);
        commonOrderData.setOrderPrice(orderRrice);
        commonOrderData.setPointsMoney(totalPointsMoney);
        commonOrderData.setPointsNum(totalPoints);
        commonOrderData.setPointsBonus(orderTotalPointsBonus);
        // 创建订单
        for(SupplierBuyVo sl:supplierData){
            TourismOrderCreateParam params = new TourismOrderCreateParam();
            params.setOrderBuyParam(tourismParam);
            params.setCommonOrderData(commonOrderData);
            params.setOrderSource(orderSource);
            params.setUser(shopUser);
            params.setSupplier(sl);
            orderIdList.add(createOrderInfo(params));
        }
        return orderIdList;
    }

    private void setOrderGrade(SupplierBuyVo supplier,CmShopUser user) {
        // 设置默认数据
        for (ProductBuyVo product:supplier.getProductList()) {
            product.setIsUserGrade(false);
            product.setGradeRatio(BigDecimal.ZERO);
            product.setGradeProductPrice(BigDecimal.ZERO);
            product.setGradeTotalMoney(BigDecimal.ZERO);
        }
        // 是否开启会员等级折扣(在积分设置获取)
        if(ShopConstant.IS_ENABLE_GRADE_N.equals(supplier.getProductList().get(0).getIsEnableGrade())){
            return;
        }
        // 计算抵扣金额
        for (ProductBuyVo product:supplier.getProductList()) {
            BigDecimal discountRatio = null;
            int aloneGradeType = 10;
            // 商品单独设置了会员折扣
            com.alibaba.fastjson.JSONObject aloneGradeEquity = JSON.parseObject(product.getAloneGradeEquity());
            if (product.getIsAloneGrade() == "1" && StringUtils.isNotEmpty(aloneGradeEquity.getString("" + user.getGradeId()))) {
                if (product.getAloneGradeType() == 10) {
                    // 折扣比例
                    discountRatio = BigDecimal.valueOf(aloneGradeEquity.getDoubleValue("" + user.getGradeId()) * 0.01).setScale(2, RoundingMode.DOWN);
                } else {
                    aloneGradeType = 20;
                    discountRatio = BigDecimal.valueOf(aloneGradeEquity.getDoubleValue("" + user.getGradeId())).divide(product.getTotalPrice(), 2, RoundingMode.DOWN);
                }
            } else {
                ShopUserGrade grade = shopUserGradeService.getById(user.getGradeId());
                // 折扣比例
                discountRatio = BigDecimal.valueOf(grade.getEquity() * 0.01);
            }
            BigDecimal gradeTotalPrice = null;
            BigDecimal gradeProductPrice = null;
            if (discountRatio.compareTo(BigDecimal.ONE) < 0) {
                // 会员折扣后的商品总金额
                if (aloneGradeType == 20) {
                    gradeTotalPrice = aloneGradeEquity.getBigDecimal("" + user.getGradeId()).multiply(new BigDecimal(product.getTotalNum()));
                    gradeProductPrice = aloneGradeEquity.getBigDecimal("" + user.getGradeId());
                } else {
                    gradeTotalPrice = product.getTotalPrice().multiply(discountRatio);
                    if (gradeTotalPrice.compareTo(BigDecimal.ZERO) < 0) {
                        gradeTotalPrice = BigDecimal.ZERO;
                    }
                    gradeProductPrice = product.getTotalPrice().multiply(discountRatio);
                }
                product.setIsUserGrade(true);
                product.setGradeRatio(discountRatio);
                product.setGradeProductPrice(gradeProductPrice);
                //会员折扣的总额差
                product.setGradeTotalMoney(product.getTotalPrice().subtract(gradeTotalPrice));
                //商品总价
                product.setTotalPrice(gradeTotalPrice);
            }
        }
    }

    private void setOrderCouponMoney(List<UserCouponVo> couponList, String couponId,CommonOrderData commonOrderData,List<SupplierBuyVo> supplierData) {
        // 设置默认数据：订单信息
        commonOrderData.setCouponId("0");
        commonOrderData.setCouponMoney(BigDecimal.ZERO);
        // 设置默认数据：订单商品列表
        for (SupplierBuyVo supplier:supplierData) {
            for (ProductBuyVo product:supplier.getProductList()) {
                product.setCouponMoney(BigDecimal.ZERO);
            }
        }
        // 如果没有可用的优惠券，直接返回
        if (oConvertUtils.isEmpty(couponId) || couponList.size() == 0) {
            return;
        }

        // 获取优惠券信息
        UserCouponVo couponInfo = null;
        for(UserCouponVo coupon:couponList){
            if(coupon.getCouponId().equals(couponId)){
                couponInfo = coupon;
                break;
            }
        }
        if (couponInfo == null) {
            return;
        }
        // 如果优惠券最底价格大于订单商品总金额，直接返回
        if (supplierData.get(0).getOrderData().getOrderTotalPrice().compareTo(couponInfo.getMinPrice())<0){
            return;
        }
        // 计算订单商品优惠券抵扣金额
        if (couponInfo.getCouponType().equals(ShopConstant.COUPON_TYPE_JMJ)) {
            //满减券
            commonOrderData.setCouponMoney(couponInfo.getReducePrice());
        }else {
            //折扣券
            // 获取订单原价
            BigDecimal actualReducedMoney = supplierData.get(0).getOrderData().getOrderTotalPrice();
            // 计算折扣率
            BigDecimal discountRate = new BigDecimal(couponInfo.getDiscount()).divide(new BigDecimal(100), 2, RoundingMode.DOWN);
            // 计算折扣金额
            BigDecimal couponMoney = actualReducedMoney.multiply(discountRate).setScale(2, RoundingMode.DOWN);
            // 设置优惠券抵扣金额
            commonOrderData.setCouponMoney(actualReducedMoney.subtract(couponMoney));
        }
        // 记录订单优惠券信息
        commonOrderData.setCouponId(couponId);
    }

    private void setOrderPoints(SupplierBuyVo supplier,CmShopUser user,JSONObject jfVo) {
        supplier.getOrderData().setPointsMoney(BigDecimal.ZERO);
        // 积分抵扣总数量
        supplier.getOrderData().setPointsNum(0);
        // 允许积分抵扣
        supplier.getOrderData().setIsAllowPoints(false);
        for(ProductBuyVo product:supplier.getProductList()){
            product.setPointsMoney(BigDecimal.ZERO);
        }
        // 积分设置(条件：后台开启下单使用积分抵扣)
        if (ShopConstant.IS_SHOP_DISCOUNT_N.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))) {
            return;
        }
        // 条件：订单金额满足[?]元
        if(supplier.getOrderData().getOrderTotalPrice().compareTo(new BigDecimal(jfVo.get(ShopConstant.FULL_ORDER_PRICE).toString())) < 0){
            return;
        }
        // 计算订单商品最多可抵扣的积分数量
        for (ProductBuyVo product:supplier.getProductList()) {
            if( jfVo.get(ShopConstant.MAX_MONEY_RATIO) == null || jfVo.getInteger(ShopConstant.MAX_MONEY_RATIO) <= 0 ) continue;
            // 最多可抵扣的金额
            BigDecimal maxPointsMoney = BigDecimal.valueOf(jfVo.getDoubleValue(ShopConstant.MAX_MONEY_RATIO) * product.getTotalPayPrice().doubleValue() * 0.01).setScale(2, RoundingMode.DOWN);
            // 最多可抵扣的积分数量
            BigDecimal maxPointsNum = maxPointsMoney.divide(BigDecimal.valueOf(jfVo.getDoubleValue(ShopConstant.DISCOUNT_RATIO)), RoundingMode.DOWN).setScale(0, RoundingMode.DOWN);
            product.setMaxPointsNum(maxPointsNum.intValue());
        }
        // 订单最多可抵扣的积分总数量
        Integer maxPointsNumCount = 0;
        if(org.apache.commons.collections4.CollectionUtils.isNotEmpty(supplier.getProductList())){
            for(ProductBuyVo productBuyVo : supplier.getProductList()){
                if(productBuyVo.getMaxPointsNum() != null){
                    maxPointsNumCount = maxPointsNumCount + productBuyVo.getMaxPointsNum();
                }
            }
        }
        // 实际可抵扣的积分数量(用户已有积分)
        int actualPointsNum = maxPointsNumCount > user.getPoints()?user.getPoints():maxPointsNumCount;
        if (actualPointsNum < 1) {
            supplier.getOrderData().setPointsMoney(BigDecimal.ZERO);
            // 积分抵扣总数量
            supplier.getOrderData().setPointsNum(0);
            // 允许积分抵扣
            supplier.getOrderData().setIsAllowPoints(true);
            return;
        }
        // 计算订单商品实际抵扣的积分数量和金额
        PointsDeductUtils.setProductPoints(supplier.getProductList(), maxPointsNumCount, actualPointsNum, jfVo);
        // 积分抵扣总金额
        BigDecimal orderPointsMoney = BigDecimal.ZERO;
        for (ProductBuyVo product:supplier.getProductList()) {
            orderPointsMoney = orderPointsMoney.add(product.getPointsMoney());
        }
        supplier.getOrderData().setPointsMoney(orderPointsMoney);
        // 积分抵扣总数量
        supplier.getOrderData().setPointsNum(actualPointsNum);
        // 允许积分抵扣
        supplier.getOrderData().setIsAllowPoints(true);
        // 减去积分抵扣
        for(ProductBuyVo product:supplier.getProductList()){
            BigDecimal value = product.getTotalPayPrice();
            // 减去积分抵扣金额
            if (supplier.getOrderData().getIsAllowPoints() && supplier.getOrderData().getIsUsePoints()) {
                value = value.subtract(product.getPointsMoney());
            }
            product.setTotalPayPrice(value);
        }
    }

    private String createOrderInfo(TourismOrderCreateParam params) {
        // 保存订单主表
        CmShopTourismOrder order = new CmShopTourismOrder();
        BeanUtils.copyProperties(params.getCommonOrderData(), order);
        order.setUserId(params.getUser().getId());
        order.setOrderNo(OrderUtils.geneOrderNo(params.getUser().getId()));
        order.setTotalPrice(params.getCommonOrderData().getOrderTotalPrice());
        order.setPayPrice(params.getCommonOrderData().getOrderPayPrice());
        order.setOrderPrice(params.getCommonOrderData().getOrderPrice());
        order.setBuyerRemark(params.getOrderBuyParam().getRemark());
        order.setOrderSource(params.getOrderSource().getSource().toString());
        order.setPointsBonus(params.getCommonOrderData().getPointsBonus());
        order.setSupplierId(params.getSupplier().getShopSupplierId());
        order.setCouponId(params.getCommonOrderData().getCouponId());
        order.setContactName(params.getOrderBuyParam().getContactName());
        order.setContactPhone(params.getOrderBuyParam().getContactPhone());
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            order.setReservationTime(sdf.parse(params.getOrderBuyParam().getReservationTime()));
        } catch (ParseException e) {
            throw new RuntimeException("日期格式解析错误");
        }
        // 积分处理
        if(!params.getOrderBuyParam().getIsUsePoints()){
            order.setPointsNum(0);
            order.setPointsMoney(new BigDecimal(0));
        }
        // 结束时间随主订单配置
        com.alibaba.fastjson.JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        TradeVo tradeVo = com.alibaba.fastjson.JSONObject.toJavaObject(vo, TradeVo.class);
        int closeDays = tradeVo.getCloseDays();
        //自动关闭时间类型,1=天,2=小时,3=分钟
        int closeType = tradeVo.getCloseType();
        if (closeDays != 0) {
            if(closeType == 1){
                order.setPayEndTime(DateUtil.offsetDay(new Date(), closeDays).toString());
            }else if(closeType == 2){
                order.setPayEndTime(DateUtil.offsetHour(new Date(), closeDays).toString());
            }else if(closeType == 3){
                order.setPayEndTime(DateUtil.offsetMinute(new Date(), closeDays).toString());
            }
        }
        SqlHelper.retBool(baseMapper.insert(order));

        // 保存商品
        List<CmShopOrderTourismProduct> list = new ArrayList<>();
        for (ProductBuyVo buyVo : params.getSupplier().getProductList()) {
            CmShopOrderTourismProduct product = new CmShopOrderTourismProduct();
            BeanUtils.copyProperties(buyVo, product);
            product.setUserId(params.getUser().getId());
            product.setOrderId(order.getId());
            product.setImageId(buyVo.getProductImage());
            product.setProductId(buyVo.getId());
            product.setDelFlag(CommonConstant.DEL_FLAG_0);
            product.setId(null);
            list.add(product);
        }
        orderTourismProductService.saveBatch(list);

        //保存出行人
        List<CmTourismTraveler> travelerList = params.getOrderBuyParam().getTravelerList();
        for (CmTourismTraveler cmTourismTraveler : travelerList) {
            cmTourismTraveler.setOrderId(order.getId());
            tourismTravelerMapper.insert(cmTourismTraveler);
        }

        // 更新商品库存 (针对下单减库存的商品)
        List<UpdateProductStockVo> productList = params.getSupplier().getProductList().stream().map(e -> {
            UpdateProductStockVo stockVo = new UpdateProductStockVo();
            BeanUtils.copyProperties(e, stockVo);
            stockVo.setProductId(e.getId());
            return stockVo;
        }).collect(Collectors.toList());
        for(UpdateProductStockVo productStockVo:productList) {
            // 下单减库存
            if (ShopConstant.DEDUCT_STOCK_XDJKC.toString().equals(productStockVo.getDeductStockType())) {
                CmShopTourismProduct tourismProduct = productService.getById(productStockVo.getProductId());
                if (oConvertUtils.isEmpty(tourismProduct)){
                    throw new RuntimeException("商品不存在");
                }
                // 累计销量
                CmShopTourismProduct tp = new CmShopTourismProduct();
                Integer salesActual = tourismProduct.getSalesActual();
                if (oConvertUtils.isEmpty(salesActual)){
                    salesActual = 0;
                }else {
                    salesActual = salesActual + productStockVo.getTotalNum();
                }
                tp.setId(productStockVo.getProductId());
                tp.setSalesActual(salesActual);
                productService.updateById(tp);
                // 检查库存是否充足
                int currentStock = tourismProduct.getTicketStock();
                int orderQuantity = productStockVo.getTotalNum();
                if (currentStock <= 0 || currentStock < orderQuantity) {
                    throw new RuntimeException("商品库存不足");
                }
                // 更新商品库存
                CmShopTourismProduct sp = new CmShopTourismProduct();
                int inventory = currentStock - orderQuantity;
                sp.setId(tourismProduct.getId());
                sp.setTicketStock(inventory);
                productService.updateById(sp);
            }
        }
        // 设置优惠券使用状态
        if (oConvertUtils.isNotEmpty(params.getOrderBuyParam().getCouponId())) {
            CmShopUserCoupon userCoupon = new CmShopUserCoupon();
            userCoupon.setId(params.getOrderBuyParam().getCouponId());
            userCoupon.setIsUse(ShopConstant.IS_USE_YSY);
            userCouponService.update(userCoupon, new LambdaUpdateWrapper<CmShopUserCoupon>()
                    .eq(CmShopUserCoupon::getCouponId, params.getOrderBuyParam().getCouponId())
                    .eq(CmShopUserCoupon::getUserId,params.getUser().getId()));
        }
        // 积分抵扣情况下扣除用户积分
        if (params.getCommonOrderData().getIsAllowPoints()
                && params.getCommonOrderData().getIsUsePoints()
                && params.getSupplier().getOrderData().getPointsNum() > 0) {
            String description = String.format("用户消费：%s", order.getOrderNo());
            CmShopUser user = userService.getById(params.getUser().getId());
            // 新增积分变动明细
            ShopUserPoints log = new ShopUserPoints();
            log.setUserId(params.getUser().getId());
            log.setValue(-params.getSupplier().getOrderData().getPointsNum());
            log.setDescription(description);
            log.setAppId(user.getAppId());
            log.setDelFlag(CommonConstant.DEL_FLAG_0);
            userPointsService.save(log);
            // 更新用户可用积分
            Integer userPoints = 0;
            if(user.getPoints() + params.getSupplier().getOrderData().getPointsNum() > 0){
                userPoints = user.getPoints() + params.getSupplier().getOrderData().getPointsNum();
            }
            userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, params.getUser().getId()).set(CmShopUser::getPoints, userPoints));
            // 用户总积分
            if(params.getSupplier().getOrderData().getPointsNum() > 0){
                CmShopUser su = new CmShopUser();
                su.setId(params.getUser().getId());
                su.setTotalPoints(params.getSupplier().getOrderData().getPointsNum());
                su.setDelFlag(CommonConstant.DEL_FLAG_0);
                userService.updateById(su);
            }
        }
        return order.getId();
    }

    private BigDecimal queryTotalPayPrice(List<String> orderIds, OrderPayVo orderPayVo, LoginUser user){
        BigDecimal payPrice = BigDecimal.ZERO;
        for(String orderId:orderIds){
            CmShopTourismOrder order = getOne(new LambdaQueryWrapper<CmShopTourismOrder>().eq(CmShopTourismOrder::getId, orderId).eq(CmShopTourismOrder::getUserId, user.getId()));
            if (oConvertUtils.isEmpty(order)) {
                throw new RuntimeException("用户订单信息不存在");
            }
            // 判断订单状态
            if (!ShopConstant.PAY_STATUS_WFG.equals(order.getPayStatus())) {
                throw new RuntimeException("很抱歉，当前订单不合法，无法支付");
            }
            // 检查是否可以支付
            CmShopOrderTourismProduct shopOrderProduct = orderTourismProductService.getOne(new LambdaQueryWrapper<CmShopOrderTourismProduct>().eq(CmShopOrderTourismProduct::getOrderId, orderId).eq(CmShopOrderTourismProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
            CmShopTourismProduct shopProduct = productService.getById(shopOrderProduct.getProductId());
            if (oConvertUtils.isEmpty(shopProduct)) {
                throw new RuntimeException("商品信息不存在");
            }
            payPrice = payPrice.add(getById(orderId).getPayPrice());
        }
        return payPrice;
    }
    private void initOrderPay(List<String> orderIds, String tradeNo) {
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new RuntimeException("订单列表不能为空");
        }
        for (String orderId : orderIds) {
            CmShopTourismOrder initOrder = new CmShopTourismOrder();
            initOrder.setId(orderId);
            initOrder.setBalance(BigDecimal.ZERO);
            initOrder.setOnlineMoney(BigDecimal.ZERO);
            initOrder.setTradeNo(tradeNo);
            updateById(initOrder);
        }
    }
    private BigDecimal paymentByBalance(List<String> orderIds, CmShopUser user, OrderPayVo orderPayParam, BigDecimal payPrice, String tradeNo) {
        if (user.getBalance().compareTo(payPrice) >= 0) {
            JSONObject attach = new JSONObject();
            if(!CollectionUtils.isEmpty(orderIds)){
                for (String orderId : orderIds) {
                    BigDecimal price = this.getById(orderId).getPayPrice();
                    CmShopTourismOrder tourismOrder = new CmShopTourismOrder();
                    tourismOrder.setId(orderId);
                    tourismOrder.setBalance(price);
                    this.updateById(tourismOrder);
                }
            }
            PayDataVo data = new PayDataVo();
            attach.put("paySource", orderPayParam.getPaySource());
            data.setAttach(attach);
            orderPayParam.setPayType(OrderPayTypeEnum.BALANCE.getValue());
            //支付成功处理
            onPaySuccess(tradeNo,ShopConstant.PAY_STATUS_WFG,OrderPayTypeEnum.BALANCE.getValue(),data);
            return BigDecimal.ZERO;
        } else {
            BigDecimal onlineMoney = payPrice.subtract(user.getBalance());
            if(!CollectionUtils.isEmpty(orderIds)){
                for (String orderId : orderIds) {
                    update(new LambdaUpdateWrapper<CmShopTourismOrder>().eq(CmShopTourismOrder::getId, orderId).set(CmShopTourismOrder::getBalance, user.getBalance()).set(CmShopTourismOrder::getPayPrice, onlineMoney));
                }
            }
            throw new RuntimeException("余额不足,请选择其他支付方式");
        }
    }

    private Boolean onPaySuccess(String tradeNo, String payStatus, String payType, PayDataVo payData){
        LambdaQueryWrapper<CmShopTourismOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmShopTourismOrder::getTradeNo, tradeNo);
        if(oConvertUtils.isNotEmpty(payStatus)){
            wrapper.eq(CmShopTourismOrder::getPayStatus, payStatus);
        }
        List<CmShopTourismOrder> orderList = list(wrapper);
        if (!CollectionUtils.isEmpty(orderList)){
            for (CmShopTourismOrder order : orderList) {
                paySuccess(order, payType, payData);
            }
        }
        return true;
    }

    private void paySuccess(CmShopTourismOrder order, String payType, PayDataVo payData){
        // 更新订单状态
        updateOrderInfo(order, payType, payData);
        // 累积用户总消费金额
        setIncPayMoney(order.getUserId(), order.getId());
        // 记录订单支付信息
        updatePayInfo(order);
    }

    private void updateOrderInfo(CmShopTourismOrder order, String payType, PayDataVo payData) {
        // 整理订单信息
        String paySource = "";
        if (payData.getAttach() != null) {
            paySource = payData.getAttach().getString("paySource");
        }
        CmShopTourismOrder updateOrder = new CmShopTourismOrder();
        updateOrder.setId(order.getId());
        updateOrder.setPayStatus(ShopConstant.PAY_STATUS_YFG);
        updateOrder.setPayTime(DateUtils.now());
        updateOrder.setPaySource(paySource);
        updateOrder.setPayType(payType);
        updateOrder.setOrderStatus(ShopConstant.ORDER_STATUS_YWC);
        if (payType == OrderPayTypeEnum.WECHAT.getValue() || payType == OrderPayTypeEnum.ALIPAY.getValue()) {
            updateOrder.setTransactionId(payData.getTransaction_id());
        }
        // 更新订单状态
        updateById(updateOrder);
    }

    private void setIncPayMoney(String userId, String orderId) {
        CmShopOrderTourismProduct shopOrderProduct = orderTourismProductService.getOne(new LambdaQueryWrapper<CmShopOrderTourismProduct>().eq(CmShopOrderTourismProduct::getOrderId, orderId).eq(CmShopOrderTourismProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (oConvertUtils.isNotEmpty(shopOrderProduct)){
            shopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, userId).setSql("`pay_money` = `pay_money` + " + shopOrderProduct.getProductPrice()));
            //更新商品库存
            String productId = shopOrderProduct.getProductId();
            CmShopTourismProduct shopProduct = productService.getById(productId);
            if (oConvertUtils.isEmpty(shopProduct)) {
                throw new RuntimeException("商品信息不存在");
            }
            //付款减库存
            if (ShopConstant.DEDUCT_STOCK_FKJKC.toString().equals(shopProduct.getDeductStockType())){
                // 检查库存是否充足
                int currentStock = shopProduct.getTicketStock();
                int orderQuantity = shopOrderProduct.getTotalNum();
                if (currentStock <= 0 || currentStock < orderQuantity) {
                    throw new RuntimeException("商品库存不足");
                }
                CmShopTourismProduct product = new CmShopTourismProduct();
                int inventory = currentStock - orderQuantity;
                product.setId(productId);
                product.setTicketStock(inventory);
                // 累计销量
                Integer salesActual = shopProduct.getSalesActual();
                if (oConvertUtils.isEmpty(salesActual)){
                    salesActual = 0;
                }else {
                    salesActual = salesActual + orderQuantity;
                }
                product.setSalesActual(salesActual);
                productService.updateById(product);
            }
        }
    }

    private void updatePayInfo(CmShopTourismOrder order){
        // 余额支付
        if(order.getBalance().compareTo(BigDecimal.ZERO) > 0){
            // 更新用户余额
            shopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).setSql("`balance` = `balance` - " + order.getBalance()));
        }
    }

}
