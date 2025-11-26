package org.jeecg.shop.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.csp.sentinel.util.function.Consumer;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.service.WxPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.PrepaidCardPayResultVo;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.params.CmGuaranteeConsumeOffline;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.*;
import org.jeecg.shop.mapper.CmShopOrderMapper;
import org.jeecg.shop.mapper.CmShopOrderRefundMapper;
import org.jeecg.shop.params.CmMyOrderAppParam;
import org.jeecg.shop.service.*;
import org.jeecg.shop.utils.*;
import org.jeecg.shop.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import org.jeecg.shop.entity.CmShopProductComment;

import static org.jeecg.shop.constant.ShopConstant.ORDER_STATUS_JXZ;


/**
 * @Description: 订单记录表
 * @Author: jeecg-boot
 * @Date: 2024-09-09
 * @Version: V1.0
 */
@Slf4j
@Service
public class CmShopOrderServiceImpl extends ServiceImpl<CmShopOrderMapper, CmShopOrder> implements ICmShopOrderService {

    @Autowired
    private ICmShopUserService shopUserService;
    @Autowired
    private ICmShopOrderProductService orderProductService;
    @Autowired
    private ICmShopOrderAddressService orderAddressService;
    @Autowired
    private ICmShopProductService productService;
    @Autowired
    private ICmShopUserAddressService userAddressService;
    @Autowired
    private ICmShopUserService userService;
    @Autowired
    private IShopUserGradeService shopUserGradeService;
    @Autowired
    private SettingUtils settingUtils;
    @Autowired
    private ICmShopOrderExtractService orderExtractService;
    @Autowired
    private IShopUserPointsService userPointsService;
    @Autowired
    private ICmShopUserCouponService userCouponService;
    @Autowired
    private ICmShopProductSkuService productSkuService;
    @Autowired
    private PayUtils payUtils;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmShopProductCommentService productCommentService;
    @Autowired
    private IShopUserBalanceService userBalanceService;
    @Autowired
    private ICmShopAppService appService;
    @Autowired
    private WxPayService wxPayService;
    @Autowired
    private WxPayUtils wxPayUtils;
    @Autowired
    private ICmShopSupplierService supplierService;
    @Autowired
    private CmShopOrderRefundMapper orderRefundMapper;
    @Autowired
    private ICmShopSupplierCapitalService supplierCapitalService;
    @Autowired
    private ICmShopOrderSettledService orderSettledService;
    @Autowired
    private ICmShopProductCategoryService productCategoryService;
    @Autowired
    private ICmShopCouponService couponService;
    @Autowired
    private ICmLiveOrdersService cmLiveOrdersService;
    @Autowired
    private ICmLiveServeService liveServeService;
    @Autowired
    private IShopConfigService shopConfigService;

    @Override
    @Transactional
    public String saveShopOrder(JSONObject jsonObject) {
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        List<SupplierBuyVo> supplierData = productService.queryOrderProductListByNow(orderBuyParam);
        return createOrder(supplierData, orderBuyParam);
    }

    @Override
    public IPage<CmShopOrder> queryPageList(Integer pageNo, Integer pageSize, CmShopOrder cmShopOrder) {

        Page<CmShopOrder> shopOrderPage = page(new Page<>(pageNo, pageSize), initQueryWrapper(cmShopOrder));
        List<CmShopOrder> shopOrderList = shopOrderPage.getRecords();

        if (!CollectionUtils.isEmpty(shopOrderList)) {

            List<String> shopUserIdList = shopOrderList.stream().map(CmShopOrder::getUserId).collect(Collectors.toList());
            List<String> orderIdList = shopOrderList.stream().map(CmShopOrder::getId).collect(Collectors.toList());
            Map<String, String> expressTypeMap = sysBaseAPI.queryDictItemsByCode("express_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));

            Map<String, CmShopUser> shopUserMap = shopUserService.list(new LambdaQueryWrapper<CmShopUser>()
                            .in(CmShopUser::getId, shopUserIdList)
                            .eq(CmShopUser::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopUser::getId, i -> i));

            Map<String, List<CmShopOrderProduct>> orderProductListMap = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>()
                            .in(CmShopOrderProduct::getOrderId, orderIdList)
                            .eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.groupingBy(CmShopOrderProduct::getOrderId));

            Map<String, CmShopOrderAddress> orderAddressMap = orderAddressService.list(new LambdaQueryWrapper<CmShopOrderAddress>()
                            .in(CmShopOrderAddress::getOrderId, orderIdList)
                            .eq(CmShopOrderAddress::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopOrderAddress::getOrderId, i -> i));

            for (CmShopOrder order : shopOrderList) {
                CmShopUser shopUser = shopUserMap.get(order.getUserId());
                List<CmShopOrderProduct> orderProductList = orderProductListMap.get(order.getId());
                CmShopOrderAddress orderAddress = orderAddressMap.get(order.getId());
                if (oConvertUtils.isNotEmpty(shopUser)) {
                    order.setNickName(shopUser.getNickname());
                }
                order.setOrderProductList(orderProductList);
                order.setOrderAddressInfo(orderAddress);
                order.setExpressName(expressTypeMap.get(order.getExpressId()));
                order.setOrderFlag(cmShopOrder.getOrderFlag());
            }
        }

        return shopOrderPage;
    }

    private LambdaQueryWrapper<CmShopOrder> initQueryWrapper(CmShopOrder cmShopOrder) {
        QueryWrapper<CmShopOrder> queryWrapper = new QueryWrapper<>();
        QueryGenerator.installAuthMplus(queryWrapper, CmShopOrder.class);
        LambdaQueryWrapper<CmShopOrder> wrapper = queryWrapper.lambda();
        wrapper.eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0);

        if (oConvertUtils.isNotEmpty(cmShopOrder.getOrderNo())) {
            wrapper.eq(CmShopOrder::getOrderNo, cmShopOrder.getOrderNo());
        }

        if (oConvertUtils.isNotEmpty(cmShopOrder.getSupplierId())) {
            wrapper.eq(CmShopOrder::getSupplierId, cmShopOrder.getSupplierId());
        }

        if (oConvertUtils.isNotEmpty(cmShopOrder.getDeliveryType())) {
            wrapper.eq(CmShopOrder::getDeliveryType, cmShopOrder.getDeliveryType());
        }

        if (oConvertUtils.isNotEmpty(cmShopOrder.getDeliveryTime())) {
            String[] deliveryTimeArr = cmShopOrder.getDeliveryTime().split(",");
            wrapper.between(CmShopOrder::getDeliveryTime, deliveryTimeArr[0], deliveryTimeArr[1]);
        }

        if (oConvertUtils.isNotEmpty(cmShopOrder.getOrderFlag())) {
            //查询商诚/餐饮订单（old）
//            List<String> categoryIdList = new ArrayList<>();
//            List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(cmShopOrder.getOrderFlag());
//
//            if (!CollectionUtils.isEmpty(categoryTreeList)) {
//                for (CategoryTree tree : categoryTreeList) {
//                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
//                    categoryIdList.addAll(idList);
//                }
//            } else {
//                categoryIdList.add("null");
//            }
//
//            List<String> orderIdList = queryOrderIdbyCategoryIdList(categoryIdList);
//            if (CollectionUtils.isEmpty(orderIdList)) {
//                wrapper.eq(CmShopOrder::getId, "null");
//            } else {
//                wrapper.in(CmShopOrder::getId, orderIdList);
//            }
            //查询商诚/餐饮订单（new）
            wrapper.eq(CmShopOrder::getOrderFlag, cmShopOrder.getOrderFlag());
        }

        if (cmShopOrder.getIsOrderApp()) {
            LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            wrapper.eq(CmShopOrder::getUserId, sysUser.getId());
        }

        wrapper.orderByDesc(CmShopOrder::getCreateTime);
        Map<String, Consumer<LambdaQueryWrapper<CmShopOrder>>> orderTypeMap = new HashMap<>();
        orderTypeMap.put(ShopConstant.ORDER_TYPE_PAYMENT, w -> {
            w.eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_WFG)
                    .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ);
        });
        orderTypeMap.put(ShopConstant.ORDER_TYPE_DELIVERY, w -> {
            w.eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_YFG)
                    .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ)
                    .eq(CmShopOrder::getDeliveryStatus, ShopConstant.DELIVERY_STATUS_WFH);
        });
        orderTypeMap.put(ShopConstant.ORDER_TYPE_RECEIVED, w -> {
            w.eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_YFG)
                    .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ)
                    .eq(CmShopOrder::getDeliveryStatus, ShopConstant.DELIVERY_STATUS_YFH)
                    .eq(CmShopOrder::getReceiptStatus, ShopConstant.RECEIPT_STATUS_WSH);
        });
        orderTypeMap.put(ShopConstant.ORDER_TYPE_COMMENT, w -> {
            w.eq(CmShopOrder::getIsComment, ShopConstant.IS_COMMENT_N)
                    .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_YWC);
        });
        orderTypeMap.put(ShopConstant.ORDER_TYPE_SIX, w -> {
            w.eq(CmShopOrder::getIsComment, ShopConstant.IS_COMMENT_Y)
                    .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_YWC);
        });
        orderTypeMap.put(ShopConstant.ORDER_TYPE_CANCEL, w -> w.eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_QX));
        orderTypeMap.put(ShopConstant.ORDER_TYPE_CANCELAPPLY, w -> w.eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_QXSQZ));
        orderTypeMap.put(ShopConstant.ORDER_TYPE_AFOOT, w -> w.eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ));

        String orderType = cmShopOrder.getOrderType();
        orderTypeMap.getOrDefault(orderType, w -> {
        }).accept(wrapper);
        return wrapper;
    }

    @Override
    public JSONArray queryOrderStatusType(String orderFlag) {
        JSONArray ja = new JSONArray();
        List<String> orderIdList = new ArrayList<>();
        //查询商诚/餐饮订单（old）
//        if (oConvertUtils.isNotEmpty(orderFlag)) {
//            List<String> categoryIdList = new ArrayList<>();
//            List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(orderFlag);
//
//            if (!CollectionUtils.isEmpty(categoryTreeList)) {
//                for (CategoryTree tree : categoryTreeList) {
//                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
//                    categoryIdList.addAll(idList);
//                }
//            } else {
//                categoryIdList.add("null");
//            }
//
//            List<String> list = queryOrderIdbyCategoryIdList(categoryIdList);
//            if (CollectionUtils.isEmpty(list)) {
//                orderIdList.add("null");
//            } else {
//                orderIdList.addAll(list);
//            }
//        }
        Map<String, String> orderTypeMap = baseMapper.queryOrderStatusTypeNew(QueryGenerator.installAuthJdbc(CmShopOrder.class), orderFlag);
        for (int i = 0; i < ShopConstant.ORDER_TYPE_KEYS.length; i++) {
            JSONObject jo = new JSONObject();
            String key = ShopConstant.ORDER_TYPE_KEYS[i];
            String label = ShopConstant.ORDER_TYPE_BABELS[i];
            String num = String.valueOf(orderTypeMap.getOrDefault(key, "0"));
            jo.put("key", key);
            jo.put("label", label);
            jo.put("num", num);
            ja.add(jo);
        }
        return ja;
    }

    @Override
    @Transactional
    public Map<String, Object> shopOrderPay(OrderPayVo orderPayVo, LoginUser sysUser) {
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
            if (orderIds.size() == 1) {
                update(new LambdaUpdateWrapper<CmShopOrder>().eq(CmShopOrder::getId, orderIds.get(0)).set(CmShopOrder::getPayPrice, onlineMoney));
            }
        }
        Object payment = null;
        // 如果需要在线支付
        if (onlineMoney.compareTo(BigDecimal.ZERO) > 0) {
            try {
                int multiple = orderIds.size() > 1 ? 1 : 0;
                // 微信支付
                if (OrderPayTypeEnum.WECHAT.getValue().equals(orderPayVo.getPayType())) {
                    payment = payUtils.onPaymentByWechat(shopUser, tradeNo, onlineMoney,
                            orderPayVo.getPaySource(), result, OrderTypeEnum.MASTER.getValue(), multiple);
                    // 微信支付版本号
                    result.put("wxPayVersion", appService.getById(shopUser.getAppId()).getWxPayKind());
                } else if (OrderPayTypeEnum.ALIPAY.getValue().equals(orderPayVo.getPayType())) {
                    // 支付宝支付
                    payment = payUtils.onPaymentByAlipay(shopUser, tradeNo, onlineMoney,
                            orderPayVo.getPaySource(),
                            OrderTypeEnum.MASTER.getValue(), multiple);
                }
            } catch (Exception e) {
                log.error("支付异常：" + e.getMessage());
                throw new RuntimeException("支付失败:" + e.getMessage());
            }
        }
        result.put("orderId", orderPayVo.getOrderId());
        result.put("payType", orderPayVo.getPayType());
        result.put("payment", payment);
        return result;
    }

    @Override
    public BigDecimal getNoSettledMoney(String supplierId) {
        QueryWrapper<CmShopOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_YFG);
        wrapper.lambda().ne(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_QX);
        wrapper.lambda().eq(CmShopOrder::getSupplierId, supplierId);
        wrapper.lambda().eq(CmShopOrder::getIsSettled, ShopConstant.ORDER_IS_SETTLED_WJS);
        wrapper.lambda().eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0);
        wrapper.select("IFNULL(sum(supplier_money),0) AS totalMoney");
        Map<String, Object> map = getMap(wrapper);
        return (BigDecimal) map.get("totalMoney");
    }

    @Override
    public Boolean delivery(Map<String, Object> paramMap) {
        CmShopOrder orderParam = JSON.parseObject(JSON.toJSONString(paramMap), CmShopOrder.class);
        if (!verifyDelivery(orderParam.getId(), orderParam.getOrderFlag())) {
            return false;
        }
        orderParam.setDeliveryStatus(ShopConstant.DELIVERY_STATUS_YFH);
        orderParam.setDeliveryTime(DateUtils.now());
        return SqlHelper.retBool(baseMapper.updateById(orderParam));
    }

    @Override
    public Boolean cancelApplyAudit(Map<String, Object> paramMap) {
        CmShopOrder order = getById(paramMap.get("orderId").toString());
        if (!ShopConstant.ORDER_STATUS_QXSQZ.equals(order.getOrderStatus()) || !ShopConstant.PAY_STATUS_YFG.equals(order.getPayStatus())) {
            throw new RuntimeException("订单不允许取消");
        }
        if (ShopConstant.APPROVAL_STATUS_TY.equals(paramMap.get("isCancel"))) {
            CmShopUser user = userService.getById(order.getUserId());
            execute(order, order.getPayPrice(), user);
            //回退商品库存
            List<UpdateProductStockVo> collect = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>()
                            .eq(CmShopOrderProduct::getOrderId, order.getId())
                            .eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().map(orderProduct -> {
                        UpdateProductStockVo vo = new UpdateProductStockVo();
                        BeanUtils.copyProperties(orderProduct, vo);
                        vo.setSkuSourceId(orderProduct.getProductSkuId());
                        return vo;
                    }).collect(Collectors.toList());
            backProductStock(collect, true);
            //回退用户积分
            String description = String.format("订单取消：%s", order.getOrderNo());
            if (order.getPointsNum() > 0) {
                // 新增积分变动明细
                ShopUserPoints log = new ShopUserPoints();
                log.setUserId(order.getUserId());
                log.setValue(order.getPointsNum());
                log.setDescription(description);
                log.setAppId(user.getAppId());
                userPointsService.save(log);
                // 更新用户可用积分
                Integer userPoints = 0;
                if (user.getPoints() + order.getPointsNum() > 0) {
                    userPoints = user.getPoints() + order.getPointsNum();
                }
                userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).set(CmShopUser::getPoints, userPoints));
                // 用户总积分
                if (order.getPointsNum() > 0) {
                    userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).setSql("`total_points` = `total_points` + " + order.getPointsNum()));
                }
            }
            order.setOrderStatus(ShopConstant.ORDER_STATUS_QX);
        } else {
            order.setOrderStatus(ShopConstant.ORDER_STATUS_JXZ);
        }
        return SqlHelper.retBool(baseMapper.updateById(order));
    }

    @Override
    @Transactional
    public Boolean receipt(String orderId) {
        CmShopOrder order = getById(orderId);
        if (oConvertUtils.isEmpty(order)) {
            throw new RuntimeException("该订单不存在");
        }
        if (!ShopConstant.DELIVERY_STATUS_YFH.equals(order.getDeliveryStatus()) || !ShopConstant.RECEIPT_STATUS_WSH.equals(order.getReceiptStatus())) {
            throw new RuntimeException("该订单不合法");
        }
        order.setId(order.getId());
        order.setReceiptStatus(ShopConstant.RECEIPT_STATUS_YSH);
        order.setReceiptTime(DateUtils.now());
        order.setOrderStatus(ShopConstant.ORDER_STATUS_YWC);
        updateById(order);
        //执行订单完成后操作
        List<CmShopOrder> orderList = new ArrayList<>();
        orderList.add(order);
        CmShopUser user = userService.getById(order.getUserId());
        return complete(orderList, user.getAppId());
    }

    @Override
    @Transactional
    public Boolean evaluate(Map<String, Object> paramMap) {
        CmShopProductComment productComment = JSON.parseObject(JSON.toJSONString(paramMap), CmShopProductComment.class);
        CmShopOrder order = getById(productComment.getOrderId());
        if (oConvertUtils.isEmpty(order)) {
            throw new RuntimeException("该订单不存在");
        }
        if (!ShopConstant.IS_COMMENT_N.equals(order.getIsComment()) || !ShopConstant.ORDER_STATUS_YWC.equals(order.getOrderStatus())) {
            throw new RuntimeException("该订单不合法");
        }
        order.setIsComment(ShopConstant.IS_COMMENT_Y);
        updateById(order);
        return productCommentService.save(initProductComment(productComment, order));
    }

    @Override
    public void scheduled(String... parameter) {
        for (String appId : parameter) {
            // 获取商城交易设置
            JSONObject trade = settingUtils.getSetting(SettingEnum.TRADE.getKey(), Integer.valueOf(appId));
            if (oConvertUtils.isEmpty(trade)) {
                log.info("商城交易信息不存在");
                return;
            }
            //获取商城设置
            JSONObject store = settingUtils.getSetting(SettingEnum.STORE.getKey(), Integer.valueOf(appId));
            if (oConvertUtils.isEmpty(store)) {
                log.info("商城信息不存在");
                return;
            }
            TradeVo tradeVo = JSON.parseObject(trade.toJSONString(), TradeVo.class);

            // 已发货订单自动确认收货
            receive(tradeVo.getReceiveDays(), Integer.valueOf(appId));
            // 已完成订单结算
            settled(tradeVo.getRefundDays(), Integer.valueOf(appId));
        }
    }

    @Override
    public List<String> queryOrderIdbyCategoryIdList(List<String> categoryIdList) {
        return baseMapper.queryOrderIdbyCategoryIdList(categoryIdList);
    }

    @Override
    public JSONObject settlement(List<SupplierBuyVo> supplierData, OrderBuyParam orderBuyParam) {
        JSONObject result = new JSONObject();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 总数据
        Integer orderTotalNum = 0;
        BigDecimal orderTotalPrice = BigDecimal.ZERO;
        BigDecimal orderPayPrice = BigDecimal.ZERO;
        BigDecimal orderSysMoney = BigDecimal.ZERO;
        BigDecimal orderSupplierMoney = BigDecimal.ZERO;
        BigDecimal orderRrice = BigDecimal.ZERO;
        BigDecimal totalPointsMoney = BigDecimal.ZERO;
        Integer totalPoints = 0;
        Integer orderTotalPointsBonus = 0;
        orderBuyParam.setIsUsePoints(false);

        // 积分设置
        JSONObject jfVo = settingUtils.getSetting(SettingEnum.POINTS.getKey(), 0);
        // 是否允许使用积分抵扣
        CommonOrderData commonOrderData = new CommonOrderData();
        if (ShopConstant.IS_SHOP_DISCOUNT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))) {
            commonOrderData.setIsAllowPoints(true);
        } else {
            commonOrderData.setIsAllowPoints(false);
        }
        // 是否使用积分抵扣
        commonOrderData.setIsUsePoints(orderBuyParam.getIsUsePoints());

        // 设置地址
        CmShopUser shopUser = userService.getById(user.getId());
        if (oConvertUtils.isEmpty(shopUser)) {
            throw new RuntimeException("用户不存在");
        }
        CmShopUserAddress userAddress = userAddressService.getById(orderBuyParam.getAddressId());
        if (oConvertUtils.isNotEmpty(userAddress)) {
            UserAddressVo addressVo = new UserAddressVo();
            BeanUtils.copyProperties(userAddress, addressVo);
            commonOrderData.setAddress(addressVo);
        }

        List<UserCouponVo> couponList = new ArrayList<>();
        //用户可自行选优惠卷列表
        List<UserCouponVo> userCouponList = new ArrayList<>();
        // 供应商
        for (SupplierBuyVo supplier : supplierData) {
            // 订单数据
            OrderData orderData = new OrderData();
            orderData.setIsAllowPoints(true);
            // 是否使用积分抵扣
            orderData.setIsUsePoints(orderBuyParam.getIsUsePoints());
            // 发货方式
            orderData.setDelivery(orderBuyParam.getDelivery());
            supplier.setOrderData(orderData);

            Integer totalNum = supplier.getProductList().stream().mapToInt(ProductBuyVo::getTotalNum).sum();
            orderTotalNum += totalNum;

            // 设置订单商品会员折扣价
            setOrderGrade(supplier, shopUser);

            // 订单商品的总金额(不含优惠券折扣)
            supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));

            // 当前用户选择的优惠券
            String couponId = orderBuyParam.getCouponId();
            String couponCateGory = orderBuyParam.getCouponCateGory();
            if (oConvertUtils.isNotEmpty(couponId)) {
                couponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                                .eq(CmShopUserCoupon::getUserId, user.getId())
                                .eq(CmShopUserCoupon::getIsUse, ShopConstant.IS_USE_WSY)
                                .eq(CmShopUserCoupon::getIsExpire, ShopConstant.IS_EXPIRE_WGQ)
                                .eq(CmShopUserCoupon::getCouponCategory,couponCateGory)
                                .eq(CmShopUserCoupon::getCouponId, couponId))
                        .stream().map(userCoupon -> {
                            UserCouponVo userCouponVo = new UserCouponVo();
                            BeanUtils.copyProperties(userCoupon, userCouponVo);
                            userCouponVo.setUserCouponId(userCoupon.getId());
                            return userCouponVo;
                        }).collect(Collectors.toList());
            }

            //用户可自行选优惠卷列表
            userCouponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getUserId, user.getId())
                            .eq(CmShopUserCoupon::getIsUse, ShopConstant.IS_USE_WSY)
                            .eq(CmShopUserCoupon::getIsExpire, ShopConstant.IS_EXPIRE_WGQ)
                            .eq(CmShopUserCoupon::getCouponCategory,couponCateGory))
                    .stream().map(userCoupon -> {
                        UserCouponVo userCouponVo = new UserCouponVo();
                        BeanUtils.copyProperties(userCoupon, userCouponVo);
                        userCouponVo.setUserCouponId(userCoupon.getId());
                        CmShopCoupon coupon = couponService.getById(userCouponVo.getCouponId());
                        if (oConvertUtils.isNotEmpty(coupon)){
                            userCouponVo.setProductIds(coupon.getProductIds());
                        }
                        return userCouponVo;
                    }).collect(Collectors.toList());

            // 计算优惠券抵扣
            this.setOrderCouponMoney(couponList, orderBuyParam.getCouponId(), commonOrderData, supplierData);

            // 计算订单商品的实际付款金额
            for (ProductBuyVo product : supplier.getProductList()) {
                BigDecimal value = product.getTotalPrice();
                // 减去优惠券抵扣金额
                value = value.subtract(commonOrderData.getCouponMoney().divide(BigDecimal.valueOf(supplierData.size()), 2, RoundingMode.HALF_UP));
                product.setTotalPayPrice(value);
            }

            orderTotalPrice = orderTotalPrice.add(supplier.getOrderData().getOrderTotalPrice());
            // 订单金额(含优惠折扣)
            supplier.getOrderData().setOrderPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            // 订单实付款金额(订单金额 + 运费)
            supplier.getOrderData().setOrderPayPrice(supplier.getOrderData().getOrderPrice().add(supplier.getOrderData().getExpressPrice() != null ? supplier.getOrderData().getExpressPrice() : BigDecimal.ZERO));
        }

        // 分账配置信息
        JSONObject vo = settingUtils.getSetting(SettingEnum.DISTRIBUTION.getKey(), 0);
        // 抽点配置
        DistributionVo distributionVo = JSONObject.parseObject(vo.toJSONString(), DistributionVo.class);
        Integer sysPercent = 0;
        Integer supplierPercent = 0;
        // 最终价格
        BigDecimal price = BigDecimal.ZERO;
        BigDecimal oPrice = BigDecimal.ZERO;
        BigDecimal sysMoney = BigDecimal.ZERO;
        BigDecimal supplierMoney = BigDecimal.ZERO;
        for (SupplierBuyVo supplier : supplierData) {
            price = price.add(supplier.getOrderData().getOrderPayPrice());
            oPrice = oPrice.add(supplier.getOrderData().getOrderPrice());
            //分账标识（1：分账 2：不分账）
            String descriptionFlag = "1";
            if (ShopConstant.DISTRIBUTION_FLAG_YES.equals(descriptionFlag)){
                // 分账
                if (oConvertUtils.isNotEmpty(distributionVo)){
                    // 分账方式(direct:直营 affiliate:连营 self:自营 assigned:指定商户)
                    String modeType = distributionVo.getModeType();
                    if ("assigned".equals(modeType)){
                        for (SupplierRatioVo supplierRatioVo : distributionVo.getSupplierRatioList()) {
                            if (supplier.getShopSupplierId().equals(supplierRatioVo.getName())){
                                supplierPercent = supplierRatioVo.getRatio();
                                sysPercent = 100 - supplierPercent;
                                // 供应商结算金额，包括运费
                                BigDecimal sm = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
                                supplierMoney = supplierMoney.add(sm.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
                                // 平台分佣金额
                                sysMoney = sysMoney.add(supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(sysPercent)).divide(new BigDecimal(100)));
                            }
                        }
                    }else {
                        supplierPercent = distributionVo.getRatio();
                        sysPercent = 100 - supplierPercent;
                        // 供应商结算金额，包括运费
                        BigDecimal sm = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
                        supplierMoney = supplierMoney.add(sm.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
                        // 平台分佣金额
                        sysMoney = sysMoney.add(supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(sysPercent)).divide(new BigDecimal(100)));                    }
                }
            }
            // 产品价格
            // 结算金额不包括运费
            for(ProductBuyVo product:supplier.getProductList()){
                product.setSupplierMoney(product.getTotalPayPrice().multiply(new BigDecimal(supplierPercent)).divide(new BigDecimal(100)));
                product.setSysMoney(product.getTotalPayPrice().multiply(new BigDecimal(sysPercent)).divide(new BigDecimal(100)));
            }
        }
        orderPayPrice = price;
        orderRrice = oPrice;
        orderSysMoney = sysMoney;
        orderSupplierMoney = supplierMoney;

        // 计算完成后再计算积分可抵扣
        for (SupplierBuyVo supplier : supplierData) {
            // 计算可用积分抵扣
            setOrderPoints(supplier, shopUser, jfVo);
            totalPointsMoney = totalPointsMoney.add(supplier.getOrderData().getPointsMoney());
            totalPoints = totalPoints + supplier.getOrderData().getPointsNum();
            // 再次计算订单最终金额
            supplier.getOrderData().setOrderPrice(orderRrice.subtract(totalPointsMoney));
            supplier.getOrderData().setOrderPayPrice(orderPayPrice.subtract(totalPointsMoney));
        }

        if (commonOrderData.getIsUsePoints()) {
            orderPayPrice = orderPayPrice.subtract(totalPointsMoney);
            orderRrice = orderRrice.subtract(totalPointsMoney);
        }

        // 初始化商品积分赠送数量
        for (SupplierBuyVo supplier : supplierData) {
            for (ProductBuyVo product : supplier.getProductList()) {
                product.setPointsBonus(0);
            }
            supplier.getOrderData().setPointsBonus(0);
        }

        // 是否开启购物送积分
        if (ShopConstant.IS_SHOP_GIFT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_GIFT_Y_SETTING_KEY))) {
            // 设置商品积分赠送数量/先计算总赠送，然后最后一个补余，订单积分赠送数量
            for (SupplierBuyVo supplier : supplierData) {
                Integer totalPointsBonus = supplier.getOrderData().getOrderPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue();
                supplier.getOrderData().setPointsBonus(totalPointsBonus);
                Integer tempPointsBonus = 0;
                long productCount = supplier.getProductList().stream().filter(product -> Objects.equals(product.getIsPointsGift(), "1")).count();
                long productIndex = 0;
                for (ProductBuyVo product : supplier.getProductList()) {
                    // 计算赠送积分数量
                    if (Objects.equals(product.getIsPointsGift(), "1")) {
                        // 最后一个
                        if (productIndex != productCount - 1) {
                            product.setPointsBonus(supplier.getOrderData().getPointsBonus() - tempPointsBonus);
                            tempPointsBonus += product.getPointsBonus();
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

        //检查优惠券是否可以使用
        List<ProductBuyVo> collect = supplierData.stream().flatMap(supplier -> supplier.getProductList().stream()).collect(Collectors.toList());
        this.checkCouponCanUse(collect,userCouponList,orderTotalPrice);

        //最终计算是否满足最低消费金额
        List<UserCouponVo> resultUserCouponList = new ArrayList<>();
        for (UserCouponVo couponVo : userCouponList) {
            boolean isCouponValid = false;
            if (ShopConstant.COUPON_APPLY_RANGE_PRODUCT.equals(couponVo.getApplyRange())) {
                if (oConvertUtils.isNotEmpty(couponVo.getProductIds())) {
                    List<String> productIds = Arrays.asList(couponVo.getProductIds().split(","));
                    for (ProductBuyVo product : collect) {
                        if (productIds.contains(product.getId())) {
                            if (product.getTotalPrice().compareTo(couponVo.getMinPrice()) >= 0) {
                                isCouponValid = true;
                                break;
                            }
                        }
                    }
                }
            } else {
                for (ProductBuyVo product : collect) {
                    if (product.getTotalPrice().compareTo(couponVo.getMinPrice()) >= 0) {
                        isCouponValid = true;
                        break;
                    }
                }
            }
            if (isCouponValid) {
                resultUserCouponList.add(couponVo);
            }
        }

        if (!CollectionUtils.isEmpty(resultUserCouponList)){
            userCouponList = new ArrayList<>(new LinkedHashSet<>(resultUserCouponList));
        }

        commonOrderData.setOrderTotalPrice(orderTotalPrice);
        commonOrderData.setOrderPayPrice(orderPayPrice);
        commonOrderData.setOrderPrice(orderRrice);
        commonOrderData.setPointsMoney(totalPointsMoney);
        commonOrderData.setPointsNum(totalPoints);
        commonOrderData.setPointsBonus(orderTotalPointsBonus);

        result.put("orderData", commonOrderData);
        result.put("supplierList", supplierData);
        result.put("couponList", userCouponList);

        return result;
    }

    @Override
    public Boolean cancelOrder(String orderId) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopOrder order = this.getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getId, orderId)
                .eq(CmShopOrder::getUserId, user.getId()).eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (oConvertUtils.isEmpty(order)) {
            throw new RuntimeException("用户订单信息不存在");
        }
        if (ShopConstant.DELIVERY_STATUS_YFH.equals(order.getDeliveryStatus())) {
            throw new RuntimeException("已发货订单不可取消");
        }
        if (!ShopConstant.ORDER_STATUS_JXZ.equals(order.getOrderStatus())) {
            throw new RuntimeException("订单状态不允许取消");
        }
        //订单是否已经付款
        if (ShopConstant.PAY_STATUS_YFG.equals(order.getPayStatus())) {
            //更新订单状态
            CmShopOrder updateBean = new CmShopOrder();
            updateBean.setId(order.getId());
            order.setOrderStatus(ShopConstant.ORDER_STATUS_QXSQZ);
            return this.updateById(order);
        }
        List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (CollectionUtils.isEmpty(orderProductList)){
            throw new RuntimeException("订单商品信息不存在");
        }
        for (CmShopOrderProduct orderProduct : orderProductList) {
            //库存计算方式为 下单减库存时商品回退库存
            if (ShopConstant.DEDUCT_STOCK_XDJKC.toString().equals(orderProduct.getDeductStockType())) {
                String productId = orderProduct.getProductId();
                Integer totalNum = orderProduct.getTotalNum();

                CmShopProductSku sku = productSkuService.getOne(new LambdaQueryWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, productId).eq(CmShopProductSku::getDelFlag, CommonConstant.DEL_FLAG_0));
                if (oConvertUtils.isEmpty(sku)) {
                    throw new RuntimeException("SKU信息缺失");
                }
                CmShopProductSku productSku = new CmShopProductSku();
                productSku.setStockNum(sku.getStockNum() + totalNum);
                productSkuService.update(productSku, new LambdaUpdateWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, productId).eq(CmShopProductSku::getDelFlag, CommonConstant.DEL_FLAG_0));
                // 回退累计销量
                CmShopProduct product = productService.getById(productId);
                CmShopProduct sp = new CmShopProduct();
                Integer salesActual = product.getSalesActual();
                if (oConvertUtils.isEmpty(salesActual)) {
                    salesActual = 0;
                } else {
                    salesActual = salesActual - totalNum;
                }
                sp.setId(product.getId());
                sp.setSalesActual(salesActual);
                productService.updateById(sp);
            }
        }

        // 回退用户优惠券
        if (oConvertUtils.isNotEmpty(order.getCouponId())) {
            CmShopUserCoupon userCoupon = new CmShopUserCoupon();
            userCoupon.setIsUse(ShopConstant.IS_USE_WSY);
            userCouponService.update(userCoupon, new LambdaQueryWrapper<CmShopUserCoupon>()
                    .eq(CmShopUserCoupon::getCouponId, order.getCouponId())
                    .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
        }
        //更新订单状态
        CmShopOrder updateBean = new CmShopOrder();
        updateBean.setId(order.getId());
        order.setOrderStatus(ShopConstant.ORDER_STATUS_QX);
        return this.updateById(order);
    }

    @Override
    public CmShopOrder queryMyOrderInfoById(String orderId, String orderFlag) {
        CmShopOrder order = new CmShopOrder();
        //生活服务订单信息
        if(ShopConstant.ORDER_FLAG_LIVE.equals(orderFlag)){
            List<CmShopOrderProduct> liveOrderProductList = new ArrayList<>();
            CmLiveOrders liveOrders = cmLiveOrdersService.getById(orderId);
            order.setId(liveOrders.getId());
            order.setOrderNo(liveOrders.getOrderNo());
            order.setTotalPrice(liveOrders.getTotalAmount());
            order.setOrderPrice(liveOrders.getRealPayAmount());
            order.setPayPrice(liveOrders.getRealPayAmount());
            order.setCreateTime(liveOrders.getCreateTime());
            String payStatus = "";
            if (ShopConstant.LIVE_PAY_STATUS_WFG.equals(liveOrders.getPayStatus())){
                payStatus = ShopConstant.PAY_STATUS_WFG;
            }else if (ShopConstant.LIVE_PAY_STATUS_YFG.equals(liveOrders.getPayStatus())){
                payStatus = ShopConstant.PAY_STATUS_YFG;
            }
            order.setPayStatus(payStatus);
            if (ShopConstant.LIVE_ORDER_STATUS_DZF.equals(liveOrders.getOrdersStatus()) || ShopConstant.LIVE_ORDER_STATUS_PDZ.equals(liveOrders.getOrdersStatus()) || ShopConstant.LIVE_ORDER_STATUS_DFW.equals(liveOrders.getOrdersStatus()) || ShopConstant.LIVE_ORDER_STATUS_FWZ.equals(liveOrders.getOrdersStatus())){
                order.setOrderStatus(ShopConstant.ORDER_STATUS_JXZ);
            }else if (ShopConstant.LIVE_ORDER_STATUS_DPJ.equals(liveOrders.getOrdersStatus()) || ShopConstant.LIVE_ORDER_STATUS_DDWC.equals(liveOrders.getOrdersStatus())){
                order.setOrderStatus(ShopConstant.ORDER_STATUS_YWC);
            }else {
                order.setOrderStatus(ShopConstant.ORDER_STATUS_QX);
            }
            order.setOrderFlag(ShopConstant.ORDER_FLAG_LIVE);
            order.setOrderLabel(ShopConstant.ORDER_LABEL_LIVE);
            if (oConvertUtils.isNotEmpty(liveOrders)){
                CmLiveServe liveServe = liveServeService.getServiceInfoById(liveOrders.getServeId());
                if (oConvertUtils.isNotEmpty(liveServe)) {
                    CmShopOrderProduct liveOrderProduct = new CmShopOrderProduct();
                    liveOrderProduct.setOrderId(liveServe.getId());
                    liveOrderProduct.setImageId(liveServe.getServeItemImg());
                    liveOrderProduct.setProductName(liveServe.getServeItemName());
                    liveOrderProduct.setProductPrice(liveOrders.getPrice());
                    liveOrderProduct.setTotalNum(liveOrders.getPurNum());
                    liveOrderProduct.setTotalPrice(liveServe.getPrice());
                    liveOrderProduct.setTotalPayPrice(liveOrders.getRealPayAmount());
                    liveOrderProduct.setCreateTime(liveOrders.getCreateTime());
                    liveOrderProductList.add(liveOrderProduct);
                }
            }
            order.setOrderProductList(liveOrderProductList);
            if (ShopConstant.LIVE_PAY_STATUS_WFG.equals(liveOrders.getPayStatus()) && ShopConstant.ORDER_STATUS_JXZ.equals(order.getOrderStatus())) {
                // 开启的支付类型
                List<String> payTypeList = appService.getPayType("wx");
                //计算订单支付剩余时间
                Date payEndTime = stringToDate(liveOrders.getPayEndTime());
                Date createTime = new Date();
                long minutes = 0L;
                // 判断当前时间是否在付款截止之前
                if (createTime.before(payEndTime)) {
                    minutes = calculateRemainingMinutes(createTime, payEndTime);
                }
                order.setPayEndTimeStr(minutes);
                order.setPayTypes(payTypeList);
            }else {
                order.setPayEndTimeStr(0L);
            }
        }else if (ShopConstant.ORDER_FLAG_SHOP.equals(orderFlag) || ShopConstant.ORDER_FLAG_RESTAURANT.equals(orderFlag)){
            //商诚/餐饮订单信息
            order = this.getById(orderId);
            if (oConvertUtils.isNotEmpty(order)) {
                Map<String, String> expressTypeMap = sysBaseAPI.queryDictItemsByCode("express_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));

                CmShopUser shopUser = shopUserService.getOne(new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).eq(CmShopUser::getDelFlag, CommonConstant.DEL_FLAG_0));
                List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
                CmShopOrderAddress orderAddress = orderAddressService.getOne(new LambdaQueryWrapper<CmShopOrderAddress>().eq(CmShopOrderAddress::getOrderId, order.getId()).eq(CmShopOrderAddress::getDelFlag, CommonConstant.DEL_FLAG_0));

                if (oConvertUtils.isNotEmpty(shopUser)) {
                    order.setNickName(shopUser.getNickname());
                }
                if (!CollectionUtils.isEmpty(orderProductList)) {
                    //只有商诚订单才有售后申请按钮控制
                    if (ShopConstant.ORDER_FLAG_SHOP.equals(orderFlag)){
                        Boolean orderRefundFlag = true;
                        //售后申请配置信息
                        JSONObject trade = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
                        if (oConvertUtils.isNotEmpty(trade)) {
                            TradeVo tradeVo = JSON.parseObject(trade.toJSONString(), TradeVo.class);
                            if (tradeVo.getRefundDays() == 0) {
                                orderRefundFlag = false;
                            }
                            Date receiptTime = DateUtils.parseDatetime(order.getReceiptTime());
                            if (ShopConstant.RECEIPT_STATUS_YSH.equals(order.getReceiptStatus()) && DateUtil.offsetDay(receiptTime, +tradeVo.getRefundDays()).isBefore(new Date())) {
                                orderRefundFlag = false;
                            }
                        }
                        //订单已完成才能申请售后
                        if(ShopConstant.ORDER_STATUS_YWC.equals(order.getOrderStatus())){
                            for (CmShopOrderProduct shopOrderProduct : orderProductList) {
                                CmShopOrderRefund orderRefund = orderRefundMapper.selectOne(new LambdaQueryWrapper<CmShopOrderRefund>()
                                        .ne(CmShopOrderRefund::getStatus, ShopConstant.REFUND_STATUS_YQX)
                                        .eq(CmShopOrderRefund::getOrderProductId, shopOrderProduct.getId()));
                                if (oConvertUtils.isEmpty(orderRefund)){
                                    shopOrderProduct.setOrderRefundFlag(orderRefundFlag);
                                }else {
                                    shopOrderProduct.setOrderRefundFlag(false);
                                    shopOrderProduct.setOrderRefundStatus(orderRefund.getStatus());
                                    shopOrderProduct.setOrderRefundId(orderRefund.getId());
                                }
                            }
                        }
                    }
                    order.setOrderProductList(orderProductList);
                }
                if (oConvertUtils.isNotEmpty(orderAddress)) {
                    order.setOrderAddressInfo(orderAddress);
                }

                order.setExpressName(expressTypeMap.get(order.getExpressId()));
                order.setOrderFlag(orderFlag);

                if (ShopConstant.PAY_STATUS_WFG.equals(order.getPayStatus()) && ShopConstant.ORDER_STATUS_JXZ.equals(order.getOrderStatus())) {
                    // 开启的支付类型
                    List<String> payTypeList = appService.getPayType(order.getPaySource());
                    //计算订单支付剩余时间
                    Date payEndTime = stringToDate(order.getPayEndTime());
                    Date createTime = new Date();
                    long minutes = 0L;
                    // 判断当前时间是否在付款截止之前
                    if (createTime.before(payEndTime)) {
                        minutes = calculateRemainingMinutes(createTime, payEndTime);
                    }
                    order.setPayEndTimeStr(minutes);
                    order.setPayTypes(payTypeList);
                }else {
                    order.setPayEndTimeStr(0L);
                }

                //只对商诚对单使用预支付类型
                if (ShopConstant.PAT_TYPE_YE.equals(order.getInPayType()) && oConvertUtils.isEmpty(order.getPayType())){
                    order.setPayType(ShopConstant.PAT_TYPE_YE);
                }else if (ShopConstant.PAT_TYPE_WX.equals(order.getInPayType()) && oConvertUtils.isEmpty(order.getPayType())){
                    order.setPayType(ShopConstant.PAT_TYPE_WX);
                }

            }
        }
        return order;
    }

    public static Date stringToDate(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(dateString);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //计算两个日期之间的剩余时间（分钟）
    public static long calculateRemainingMinutes(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        long differenceInMillis = endDate.getTime() - startDate.getTime();
        return differenceInMillis / (1000 * 60);
    }

    /**
     * 未支付订单自动关闭
     */
    @Override
    public void close() {
        // 查询截止时间未支付的订单
        List<CmShopOrder> items = this.list(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_WFG)
                .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ)
                .eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0)
                .ne(CmShopOrder::getOrderSource, 80)
                .isNotNull(CmShopOrder::getPayEndTime)
                .lt(CmShopOrder::getPayEndTime, DateUtils.formatDate(new Date(), "yyyy-MM-dd HH:mm:ss")));
        // 订单id集
        List<String> orderIds = items.stream().map(CmShopOrder::getId).collect(Collectors.toList());
        // 取消订单事件
        if (orderIds.size() > 0) {
            for (CmShopOrder order : items) {
                CmShopUser user = userService.getById(order.getUserId());
                // 回退商品库存
                List<UpdateProductStockVo> collect = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>()
                                .eq(CmShopOrderProduct::getOrderId, order.getId())
                                .eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0))
                        .stream().map(orderProduct -> {
                            UpdateProductStockVo vo = new UpdateProductStockVo();
                            BeanUtils.copyProperties(orderProduct, vo);
                            vo.setSkuSourceId(orderProduct.getProductSkuId());
                            return vo;
                        }).collect(Collectors.toList());
                backProductStock(collect, false);
                // 回退用户积分
                String description = String.format("订单取消：%s", order.getOrderNo());
                if (order.getPointsNum() > 0) {
                    // 新增积分变动明细
                    ShopUserPoints log = new ShopUserPoints();
                    log.setUserId(order.getUserId());
                    log.setValue(order.getPointsNum());
                    log.setDescription(description);
                    log.setAppId(user.getAppId());
                    userPointsService.save(log);
                    // 更新用户可用积分
                    Integer userPoints = 0;
                    if (user.getPoints() + order.getPointsNum() > 0) {
                        userPoints = user.getPoints() + order.getPointsNum();
                    }
                    userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).set(CmShopUser::getPoints, userPoints));
                    // 用户总积分
                    if (order.getPointsNum() > 0) {
                        userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).setSql("`total_points` = `total_points` + " + order.getPointsNum()));
                    }
                }
                // 回退用户优惠券
                if (oConvertUtils.isNotEmpty(order.getCouponId())) {
                    CmShopUserCoupon userCoupon = new CmShopUserCoupon();
                    userCoupon.setIsUse(ShopConstant.IS_USE_WSY);
                    userCouponService.update(userCoupon, new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getCouponId, order.getCouponId())
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
                }
            }
            // 批量更新订单状态为已取消
            this.update(new LambdaUpdateWrapper<CmShopOrder>().in(CmShopOrder::getId, orderIds).set(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_QX));
        }
        // 记录日志
        if (orderIds.size() > 0) {
            log.info(String.format("order scheduled close orderIds:%s", orderIds));
        }
        //用户优惠卷过期后自动设置状态
        this.userCouponExpire();
    }

    @Override
    public List<CmShopOrder> queryMyOrderInfoByIds(List<String> orderIdList, String orderFlag) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<CmShopOrder> orderList = this.list(new LambdaQueryWrapper<CmShopOrder>()
                .in(CmShopOrder::getId, orderIdList)
                .eq(CmShopOrder::getUserId, user.getId())
                .eq(CmShopOrder::getPayStatus, ShopConstant.PAY_STATUS_WFG)
                .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_JXZ)
                .eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (!CollectionUtils.isEmpty(orderList)) {
            for (CmShopOrder order : orderList) {
                Map<String, String> expressTypeMap = sysBaseAPI.queryDictItemsByCode("express_type").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
                CmShopUser shopUser = shopUserService.getOne(new LambdaQueryWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).eq(CmShopUser::getDelFlag, CommonConstant.DEL_FLAG_0));
                List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
                CmShopOrderAddress orderAddress = orderAddressService.getOne(new LambdaQueryWrapper<CmShopOrderAddress>().eq(CmShopOrderAddress::getOrderId, order.getId()).eq(CmShopOrderAddress::getDelFlag, CommonConstant.DEL_FLAG_0));
                if (oConvertUtils.isNotEmpty(shopUser)) {
                    order.setNickName(shopUser.getNickname());
                }
                if (!CollectionUtils.isEmpty(orderProductList)) {
                    order.setOrderProductList(orderProductList);
                }
                if (oConvertUtils.isNotEmpty(orderAddress)) {
                    order.setOrderAddressInfo(orderAddress);
                }
                order.setExpressName(expressTypeMap.get(order.getExpressId()));
                order.setOrderFlag(orderFlag);
            }
        }
        return orderList;
    }

    /**
     * 查询我的订单（商品、餐饮、生活服务）
     */
    @Override
    public List<CmMyOrderAppVo> queryMyOrderList(CmMyOrderAppParam param) {
        return baseMapper.queryMyOrderList(param);
    }

    @Override
    public Integer queryMyOrderCount(CmMyOrderAppParam param) {
        return baseMapper.queryMyOrderCount(param);
    }

    @Override
    public String queryShopOrderFlag(String orderId) {
        return baseMapper.queryShopOrderFlag(orderId);
    }

    @Override
    public Boolean updateOrderPrice(String orderId, BigDecimal updatePrice) {
        CmShopOrder order = this.getById(orderId);
        if (oConvertUtils.isEmpty(order)){
            throw new RuntimeException("订单不存在");
        }
        if(!ShopConstant.PAY_STATUS_WFG.equals(order.getPayStatus())){
            throw new RuntimeException("订单不合法");
        }
        // 实际付款金额
        BigDecimal payPrice = updatePrice.setScale(2,RoundingMode.DOWN);
        if(payPrice.compareTo(BigDecimal.ZERO) <=0 ){
            throw new RuntimeException("订单实付款价格不能为0.00元");
        }
        order.setPayPrice(payPrice);
        order.setOrderPrice(updatePrice);
        order.setUpdatePrice(updatePrice.subtract(order.getTotalPrice()));
        return this.updateById(order);
    }

    @Override
    public Boolean addOrderRemark(String orderId, String remark) {
        CmShopOrder order = this.getById(orderId);
        if (oConvertUtils.isEmpty(order)){
            throw new RuntimeException("订单不存在");
        }
        order.setRemark(remark);
        return this.updateById(order);
    }

    @Override
    public Boolean refundEvaluate(CmShopOrder order, BigDecimal money, CmShopUser user) {
        return this.execute(order,money,user);
    }

    @Override
    public JSONObject querySupplierOrderStatusType(String supplierId) {
        return baseMapper.querySupplierOrderStatusType(supplierId);
    }

    /**
     * 用户优惠卷过期
     */
    private void userCouponExpire() {
        List<CmShopUserCoupon> userCouponList = userCouponService.list(new Page<>(1, 30), new LambdaQueryWrapper<CmShopUserCoupon>()
                .eq(CmShopUserCoupon::getIsUse, ShopConstant.IS_USE_WSY)
                .eq(CmShopUserCoupon::getIsExpire, ShopConstant.IS_EXPIRE_WGQ)
                .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (CollectionUtils.isEmpty(userCouponList)) {
            return;
        }
        for (CmShopUserCoupon userCoupon : userCouponList) {
            CmShopCoupon coupon = couponService.getById(userCoupon.getCouponId());
            if (oConvertUtils.isEmpty(coupon)) {
                return;
            }
            // 优惠券到期类型
            if (ShopConstant.COUPON_EXPIRE_TYPE_LQHSX.equals(coupon.getExpireType())) {
                // 领取后生效的有效天数
                Integer expireDay = coupon.getExpireDay();
                // 用户领取时间
                Date createTime = userCoupon.getCreateTime();
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(createTime);
                calendar.add(Calendar.DAY_OF_YEAR, expireDay);
                // 获取优惠券过期时间
                Date expireTime = calendar.getTime();
                if (new Date().after(expireTime)) {
                    userCoupon.setIsExpire(ShopConstant.IS_EXPIRE_YGQ);
                    userCouponService.updateById(userCoupon);
                }
            } else if (ShopConstant.COUPON_TYPE_ZKJ.equals(coupon.getExpireType())) {
                // 固定时间有效期范围内
                String startTimeStr = coupon.getStartTime();
                String endTimeStr = coupon.getEndTime();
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
                }
                if (startTime != null && startTime.after(new Date())) {

                }
                if (endTime != null && endTime.before(new Date())) {
                    userCoupon.setIsExpire(ShopConstant.IS_EXPIRE_YGQ);
                    userCouponService.updateById(userCoupon);
                }
            }
        }
    }

    /**
     * 检查优惠券是否可以使用
     */
    private void checkCouponCanUse(List<ProductBuyVo> collect,List<UserCouponVo> userCouponList,BigDecimal orderTotalPrice) {
        for (int i = userCouponList.size() - 1; i >= 0; i--) {
            UserCouponVo couponVo = userCouponList.get(i);
            CmShopCoupon cmShopCoupon = couponService.getById(couponVo.getCouponId());
            if (cmShopCoupon == null) {
                userCouponList.remove(i);
                continue;
            }

            // 检查优惠券到期类型
            if (ShopConstant.COUPON_EXPIRE_TYPE_LQHSX.equals(couponVo.getExpireType())) {
                //领取后生效
                Integer expireDay = cmShopCoupon.getExpireDay();
                Date createTime = couponVo.getCreateTime();
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(createTime);
                calendar.add(Calendar.DAY_OF_YEAR, expireDay);
                Date expireTime = calendar.getTime();
                if (new Date().after(expireTime)) {
                    userCouponList.remove(i);
                    continue;
                }
            } else if (ShopConstant.COUPON_EXPIRE_TYPE_GDSJ.equals(couponVo.getExpireType())) {
                // 固定时间有效期范围内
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
                    userCouponList.remove(i);
                    continue;
                }
                if (startTime != null && startTime.after(new Date())) {
                    userCouponList.remove(i);
                    continue;
                }
                if (endTime != null && endTime.before(new Date())) {
                    userCouponList.remove(i);
                    continue;
                }
            }

            // 检查优惠券是否限制商品使用
            if (ShopConstant.COUPON_APPLY_RANGE_PRODUCT.equals(couponVo.getApplyRange())) {
                if (oConvertUtils.isNotEmpty(couponVo.getProductIds())) {
                    List<String> productIds = Arrays.asList(couponVo.getProductIds().split(","));
                    if (collect.size() > 1) {
                        // 多个商品，只要包含一种限购商品就不检查是否限制商品使用
                        if (!collect.stream().anyMatch(product -> productIds.contains(product.getId()))) {
                            userCouponList.remove(i);
                            continue;
                        }
                    } else {
                        // 只有一个商品，校验优惠券是否限制商品使用
                        if (!productIds.contains(collect.get(0).getId())) {
                            userCouponList.remove(i);
                            continue;
                        }
                    }
                }
            }
        }

        // 移除那些商品总价小于优惠券最低消费金额的优惠券
        for (int i = userCouponList.size() - 1; i >= 0; i--) {
            UserCouponVo couponVo = userCouponList.get(i);
            if (orderTotalPrice.compareTo(couponVo.getMinPrice()) < 0) {
                userCouponList.remove(i);
                continue;
            }
        }
    }

    private void settled(Integer refundDays, Integer appId) {
        // 获取已完成的订单（未累积用户实际消费金额）
        // 条件1：订单状态：已完成
        // 条件2：超出售后期限
        // 条件3：is_settled 为 0（不允许申请售后）
        // 截止时间
        Date deadlineTime = DateUtil.offsetDay(new Date(), -refundDays);
        // 查询订单列表
        List<CmShopOrder> orderList = list(new LambdaQueryWrapper<CmShopOrder>()
                .eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0)
                .eq(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_YWC)
                .eq(CmShopOrder::getIsSettled, ShopConstant.ORDER_IS_SETTLED_WJS)
                .le(CmShopOrder::getReceiptTime, deadlineTime));
        // 过滤掉不是当前小程序的订单
        orderList.removeIf(order -> {
            CmShopSupplier supplier = supplierService.getById(order.getSupplierId());
            return oConvertUtils.isNotEmpty(supplier) && !appId.equals(supplier.getAppId());
        });
        // 订单id集
        List<String> orderIds = orderList.stream().map(CmShopOrder::getId).collect(Collectors.toList());
        // 订单结算服务
        if (orderList.size() > 0) {
            // 累积用户实际消费金额
            setIncUserData(orderList);
            // 将订单设置为已结算
            update(new LambdaUpdateWrapper<CmShopOrder>().in(CmShopOrder::getId, orderIds).set(CmShopOrder::getIsSettled, ShopConstant.ORDER_IS_SETTLED_YJS));
            // 供应商结算
            setIncSupplierMoney(orderList, appId);
        }
        // 记录日志
        if (orderIds.size() > 0) {
            log.info(String.format("订单结算可申请售后天数:%s 最后期限时间:%s 订单id:%s", refundDays, deadlineTime, orderIds));
        }
    }

    private void receive(Integer receiveDays, Integer appId) {
        // 截止时间
        if (receiveDays < 1) return;
        Date deadlineTime = DateUtil.offsetDay(new Date(), -receiveDays);
        // 条件
        List<CmShopOrder> orderList = list(new LambdaQueryWrapper<CmShopOrder>()
                .eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0)
                .eq(CmShopOrder::getDeliveryStatus, ShopConstant.DELIVERY_STATUS_YFH)
                .eq(CmShopOrder::getReceiptStatus, ShopConstant.RECEIPT_STATUS_WSH)
                .le(CmShopOrder::getDeliveryTime, deadlineTime));

        // 过滤掉不是当前小程序的订单
        orderList.removeIf(order -> {
            CmShopSupplier supplier = supplierService.getById(order.getSupplierId());
            return oConvertUtils.isNotEmpty(supplier) && !appId.equals(supplier.getAppId());
        });

        // 订单id集
        List<String> orderIds = orderList.stream().map(CmShopOrder::getId).collect(Collectors.toList());
        if (orderIds.size() > 0) {
            // 更新订单收货状态
            update(new LambdaUpdateWrapper<CmShopOrder>()
                    .in(CmShopOrder::getId, orderIds).set(CmShopOrder::getReceiptStatus, ShopConstant.RECEIPT_STATUS_YSH)
                    .set(CmShopOrder::getOrderStatus, ShopConstant.ORDER_STATUS_YWC)
                    .set(CmShopOrder::getReceiptTime, new Date()));
            // 批量处理已完成的订单
            complete(orderList, appId);
        }
        // 记录日志
        if (orderIds.size() > 0) {
            log.info(String.format("订单自动收货天数:%s 最后期限时间:%s 订单id:%s", receiveDays, deadlineTime, orderIds));
        }
    }

    private String createOrder(List<SupplierBuyVo> supplierData, OrderBuyParam orderBuyParam) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 总数据
        Integer orderTotalNum = 0;
        BigDecimal orderTotalPrice = BigDecimal.ZERO;
        BigDecimal orderPayPrice = BigDecimal.ZERO;
        BigDecimal orderRrice = BigDecimal.ZERO;
        BigDecimal totalPointsMoney = BigDecimal.ZERO;
        Integer totalPoints = 0;
        Integer orderTotalPointsBonus = 0;
        BigDecimal orderSysMoney = BigDecimal.ZERO;
        BigDecimal orderSupplierMoney = BigDecimal.ZERO;
        orderBuyParam.setIsUsePoints(false);

        // 积分设置
        JSONObject jfVo = settingUtils.getSetting(SettingEnum.POINTS.getKey(), 0);
        // 是否允许使用积分抵扣
        CommonOrderData commonOrderData = new CommonOrderData();
        if (ShopConstant.IS_SHOP_DISCOUNT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))) {
            commonOrderData.setIsAllowPoints(true);
        } else {
            commonOrderData.setIsAllowPoints(false);
        }
        // 是否使用积分抵扣
        commonOrderData.setIsUsePoints(orderBuyParam.getIsUsePoints());

        // 设置地址
        CmShopUser shopUser = userService.getById(user.getId());
        if (oConvertUtils.isEmpty(shopUser)) {
            throw new RuntimeException("用户不存在");
        }
        CmShopUserAddress userAddress = userAddressService.getById(orderBuyParam.getAddressId());
        if (oConvertUtils.isEmpty(userAddress)) {
            throw new RuntimeException("用户地址不存在,请设置");
        }

        UserAddressVo addressVo = new UserAddressVo();
        BeanUtils.copyProperties(userAddress, addressVo);
        commonOrderData.setAddress(addressVo);

        List<UserCouponVo> couponList = new ArrayList<>();
        // 供应商
        for (SupplierBuyVo supplier : supplierData) {
            // 订单数据
            OrderData orderData = new OrderData();
            orderData.setIsAllowPoints(true);
            // 是否使用积分抵扣
            orderData.setIsUsePoints(orderBuyParam.getIsUsePoints());
            // 发货方式
            orderData.setDelivery(orderBuyParam.getDelivery());
            supplier.setOrderData(orderData);

            Integer totalNum = supplier.getProductList().stream().mapToInt(ProductBuyVo::getTotalNum).sum();
            orderTotalNum += totalNum;

            // 设置订单商品会员折扣价
            setOrderGrade(supplier, shopUser);

            // 订单商品的总金额(不含优惠券折扣)
            supplier.getOrderData().setOrderTotalPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));

            // 当前用户选择的优惠券
            if (oConvertUtils.isNotEmpty(orderBuyParam.getCouponId())) {
                couponList = userCouponService.list(new LambdaQueryWrapper<CmShopUserCoupon>()
                                .eq(CmShopUserCoupon::getUserId, user.getId())
                                .eq(CmShopUserCoupon::getIsUse, ShopConstant.IS_USE_WSY)
                                .eq(CmShopUserCoupon::getIsExpire, ShopConstant.IS_EXPIRE_WGQ)
                                .eq(CmShopUserCoupon::getCouponId, orderBuyParam.getCouponId()))
                        .stream().map(userCoupon -> {
                            UserCouponVo userCouponVo = new UserCouponVo();
                            BeanUtils.copyProperties(userCoupon, userCouponVo);
                            userCouponVo.setUserCouponId(userCoupon.getId());
                            return userCouponVo;
                        }).collect(Collectors.toList());
            }
            // 计算优惠券抵扣
            this.setOrderCouponMoney(couponList, orderBuyParam.getCouponId(), commonOrderData, supplierData);

            // 计算订单商品的实际付款金额
            for (ProductBuyVo product : supplier.getProductList()) {
                BigDecimal value = product.getTotalPrice();
                // 减去优惠券抵扣金额
                value = value.subtract(commonOrderData.getCouponMoney().divide(BigDecimal.valueOf(supplierData.size()), 2, RoundingMode.HALF_UP));
                product.setTotalPayPrice(value);
            }

            orderTotalPrice = orderTotalPrice.add(supplier.getOrderData().getOrderTotalPrice());
            // 订单金额(含优惠折扣)
            supplier.getOrderData().setOrderPrice(supplier.getProductList().stream().map(ProductBuyVo::getTotalPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
            // 订单实付款金额(订单金额 + 运费)
            supplier.getOrderData().setOrderPayPrice(supplier.getOrderData().getOrderPrice().add(supplier.getOrderData().getExpressPrice() != null ? supplier.getOrderData().getExpressPrice() : BigDecimal.ZERO));
        }

        // 分账配置信息
        JSONObject vo = settingUtils.getSetting(SettingEnum.DISTRIBUTION.getKey(), 0);        // 抽点配置
        DistributionVo distributionVo = JSONObject.parseObject(vo.toJSONString(), DistributionVo.class);
        Integer sysPercent = 0;
        Integer supplierPercent = 0;
        // 最终价格
        BigDecimal price = BigDecimal.ZERO;
        BigDecimal oPrice = BigDecimal.ZERO;
        BigDecimal sysMoney = BigDecimal.ZERO;
        BigDecimal supplierMoney = BigDecimal.ZERO;
        for (SupplierBuyVo supplier : supplierData) {
            price = price.add(supplier.getOrderData().getOrderPayPrice());
            oPrice = oPrice.add(supplier.getOrderData().getOrderPrice());
            //分账标识（1：分账 2：不分账）
            String descriptionFlag = "1";
            if (ShopConstant.DISTRIBUTION_FLAG_YES.equals(descriptionFlag)){
                // 分账
                if (oConvertUtils.isNotEmpty(distributionVo)){
                    // 分账方式(direct:直营 affiliate:连营 self:自营 assigned:指定商户)
                    String modeType = distributionVo.getModeType();
                    boolean isConfigured = false;
                    if (ShopConstant.DISTRIBUTION_TYPE_ASSIGNED.equals(modeType)){
                        for (SupplierRatioVo supplierRatioVo : distributionVo.getSupplierRatioList()) {
                            if (supplier.getShopSupplierId().equals(supplierRatioVo.getName())){
                                supplierPercent = supplierRatioVo.getRatio();
                                sysPercent = 100 - supplierPercent;
                                isConfigured = true;
                                break;
                            }
                        }
                        // 如果没有配置分账，则100%给供应商
                        if (!isConfigured) {
                            supplierPercent = 100;
                            sysPercent = 0;
                        }
                    }else {
                        supplierPercent = distributionVo.getRatio();
                        sysPercent = 100 - supplierPercent;
                    }
                    // 供应商结算金额，包括运费
                    BigDecimal sm = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
                    supplierMoney = supplierMoney.add(sm.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
                    // 平台分佣金额
                    sysMoney = sysMoney.add(supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(sysPercent)).divide(new BigDecimal(100)));
                } else {
                    // 没有分账配置，默认100%给供应商
                    supplierPercent = 100;
                    sysPercent = 0;
                    BigDecimal sm = supplier.getOrderData().getOrderPrice().multiply(BigDecimal.valueOf(supplierPercent)).divide(new BigDecimal(100));
                    supplierMoney = supplierMoney.add(sm.add(supplier.getOrderData().getExpressPrice()!=null?supplier.getOrderData().getExpressPrice():BigDecimal.ZERO));
                    sysMoney = sysMoney.add(BigDecimal.ZERO);
                }
            }
            // 产品价格
            // 结算金额不包括运费
            for(ProductBuyVo product:supplier.getProductList()){
                product.setSupplierMoney(product.getTotalPayPrice().multiply(new BigDecimal(supplierPercent)).divide(new BigDecimal(100)));
                product.setSysMoney(product.getTotalPayPrice().multiply(new BigDecimal(sysPercent)).divide(new BigDecimal(100)));
            }
        }
        orderPayPrice = price;
        orderRrice = oPrice;
        orderSysMoney = sysMoney;
        orderSupplierMoney = supplierMoney;

        // 计算完成后再计算积分可抵扣
        for (SupplierBuyVo supplier : supplierData) {
            // 计算可用积分抵扣
            setOrderPoints(supplier, shopUser, jfVo);
            totalPointsMoney = totalPointsMoney.add(supplier.getOrderData().getPointsMoney());
            totalPoints = totalPoints + supplier.getOrderData().getPointsNum();
            // 再次计算订单最终金额
            supplier.getOrderData().setOrderPrice(orderRrice.subtract(totalPointsMoney));
            supplier.getOrderData().setOrderPayPrice(orderPayPrice.subtract(totalPointsMoney));
        }

        if (commonOrderData.getIsUsePoints()) {
            orderRrice = orderRrice.subtract(totalPointsMoney);
            orderPayPrice = orderPayPrice.subtract(totalPointsMoney);
        }

        // 初始化商品积分赠送数量
        for (SupplierBuyVo supplier : supplierData) {
            for (ProductBuyVo product : supplier.getProductList()) {
                product.setPointsBonus(0);
            }
            supplier.getOrderData().setPointsBonus(0);
        }

        // 是否开启购物送积分
        if (ShopConstant.IS_SHOP_GIFT_Y.equals(jfVo.get(ShopConstant.IS_SHOP_GIFT_Y_SETTING_KEY))) {
            // 设置商品积分赠送数量/先计算总赠送，然后最后一个补余，订单积分赠送数量
            for (SupplierBuyVo supplier : supplierData) {
                Integer totalPointsBonus = supplier.getOrderData().getOrderPrice().multiply(new BigDecimal(jfVo.get(ShopConstant.GIFTRATIO).toString())).divide(new BigDecimal(100)).intValue();
                supplier.getOrderData().setPointsBonus(totalPointsBonus);
                Integer tempPointsBonus = 0;
                long productCount = supplier.getProductList().stream().filter(product -> Objects.equals(product.getIsPointsGift(), "1")).count();
                long productIndex = 0;
                for (ProductBuyVo product : supplier.getProductList()) {
                    // 计算赠送积分数量
                    if (Objects.equals(product.getIsPointsGift(), "1")) {
                        // 最后一个
                        if (productIndex != productCount - 1) {
                            product.setPointsBonus(supplier.getOrderData().getPointsBonus() - tempPointsBonus);
                            tempPointsBonus += product.getPointsBonus();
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
        // 创建主订单
        OrderCreateParam params = new OrderCreateParam();
        params.setOrderBuyParam(orderBuyParam);
        params.setCommonOrderData(commonOrderData);
        params.setUser(shopUser);
        params.setSupplier(new SupplierBuyVo()); // 创建一个空的 SupplierBuyVo 对象
        params.getSupplier().setProductList(supplierData.stream()
                .flatMap(supplier -> supplier.getProductList().stream())
                .collect(Collectors.toList())); // 将所有商品汇总到一个列表中
        params.getSupplier().setShopSupplierId(supplierData.get(0).getShopSupplierId());
        params.setOrderSupplierMoney(orderSupplierMoney);
        params.setOrderSysMoney(orderSysMoney);
        params.setOrderFlag(orderBuyParam.getCartType());
        return createOrderInfo(params);
    }

    @Override
    public void setOrderPoints(SupplierBuyVo supplier, CmShopUser user, JSONObject jfVo) {
        supplier.getOrderData().setPointsMoney(BigDecimal.ZERO);
        // 积分抵扣总数量
        supplier.getOrderData().setPointsNum(0);
        // 允许积分抵扣
        supplier.getOrderData().setIsAllowPoints(false);
        for (ProductBuyVo product : supplier.getProductList()) {
            product.setPointsMoney(BigDecimal.ZERO);
        }
        // 积分设置(条件：后台开启下单使用积分抵扣)
        if (ShopConstant.IS_SHOP_DISCOUNT_N.equals(jfVo.get(ShopConstant.IS_SHOP_DISCOUNT_SETTING_KEY))) {
            return;
        }
        // 条件：订单金额满足[?]元
        if (supplier.getOrderData().getOrderTotalPrice().compareTo(new BigDecimal(jfVo.get(ShopConstant.FULL_ORDER_PRICE).toString())) < 0) {
            return;
        }
        // 计算订单商品最多可抵扣的积分数量
        for (ProductBuyVo product : supplier.getProductList()) {
            if (jfVo.get(ShopConstant.MAX_MONEY_RATIO) == null || jfVo.getInteger(ShopConstant.MAX_MONEY_RATIO) <= 0)
                continue;
            // 最多可抵扣的金额
            BigDecimal totalPayPrice = (product.getTotalPayPrice() != null) ? product.getTotalPayPrice() : (product.getTotalPrice() != null ? product.getTotalPrice() : BigDecimal.ZERO);
            BigDecimal maxPointsMoney = BigDecimal.valueOf(jfVo.getDoubleValue(ShopConstant.MAX_MONEY_RATIO) * totalPayPrice.doubleValue() * 0.01).setScale(2, RoundingMode.DOWN);
            // 最多可抵扣的积分数量
            BigDecimal maxPointsNum = maxPointsMoney.divide(BigDecimal.valueOf(jfVo.getDoubleValue(ShopConstant.DISCOUNT_RATIO)), RoundingMode.DOWN).setScale(0, RoundingMode.DOWN);
            product.setMaxPointsNum(maxPointsNum.intValue());
            // 如果超过商品最大抵扣数量
            if (product.getMaxPointsDiscount() != 0 && product.getMaxPointsNum() > product.getMaxPointsDiscount()) {
                product.setMaxPointsNum(product.getMaxPointsDiscount());
            }
        }
        // 订单最多可抵扣的积分总数量
        Integer maxPointsNumCount = 0;
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(supplier.getProductList())) {
            for (ProductBuyVo productBuyVo : supplier.getProductList()) {
                if (productBuyVo.getMaxPointsNum() != null) {
                    maxPointsNumCount = maxPointsNumCount + productBuyVo.getMaxPointsNum();
                }
            }
        }
        // 实际可抵扣的积分数量(用户已有积分)
        int actualPointsNum = maxPointsNumCount > user.getPoints() ? user.getPoints() : maxPointsNumCount;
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
        for (ProductBuyVo product : supplier.getProductList()) {
            orderPointsMoney = orderPointsMoney.add(product.getPointsMoney());
        }
        supplier.getOrderData().setPointsMoney(orderPointsMoney);
        // 积分抵扣总数量
        supplier.getOrderData().setPointsNum(actualPointsNum);
        // 允许积分抵扣
        supplier.getOrderData().setIsAllowPoints(true);
        // 减去积分抵扣
        for (ProductBuyVo product : supplier.getProductList()) {
            BigDecimal value = product.getTotalPayPrice();
            // 减去积分抵扣金额
            if (supplier.getOrderData().getIsAllowPoints() && supplier.getOrderData().getIsUsePoints()) {
                value = value.subtract(product.getPointsMoney());
            }
            product.setTotalPayPrice(value);
        }
    }

    @Override
    public CmGuaranteeConsumeParam buildGuaranteeConsumeParam(String orderId) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 是否多订单
        List<String> orderIds = Arrays.stream(orderId.split(",")).map(String::toString).collect(Collectors.toList());
        // 在线支付金额
        BigDecimal payPrice = BigDecimal.ZERO;
        //订单金额
        BigDecimal orderPrice = BigDecimal.ZERO;
        // 收款人列表
        List<JSONObject> receiverJson = new ArrayList<>();
        for (String id : orderIds) {
            CmShopOrder order = getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getId, id).eq(CmShopOrder::getUserId, sysUser.getId()));
            if (oConvertUtils.isEmpty(order)) {
                throw new RuntimeException("用户订单信息不存在");
            }
            // 判断订单状态
            if (!ShopConstant.PAY_STATUS_WFG.equals(order.getPayStatus())) {
                throw new RuntimeException("很抱歉，当前订单不合法，无法支付");
            }
            // 检查是否可以支付
            List<CmShopOrderProduct> shopOrderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, id).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
            if (CollectionUtils.isEmpty(shopOrderProductList)) {
                throw new RuntimeException("订单商品信息不存在");
            }
            for (CmShopOrderProduct shopOrderProduct : shopOrderProductList) {
                CmShopProduct shopProduct = productService.queryProductInfoById(shopOrderProduct.getProductId());
                if (oConvertUtils.isEmpty(shopProduct)) {
                    throw new RuntimeException("商品信息不存在");
                }
                // 判断商品是否下架
                if (!ShopConstant.PRODUCT_STATUS_XSZ.equals(shopProduct.getProductStatus())) {
                    throw new RuntimeException(String.format("很抱歉，该商品 [%s] 已下架", shopProduct.getProductName()));
                }
            }
            payPrice = payPrice.add(order.getPayPrice());
            orderPrice = orderPrice.add(order.getOrderPrice());

            CmShopSupplier shopSupplier = supplierService.getById(order.getSupplierId());
            if (oConvertUtils.isNotEmpty(shopSupplier)){
                // 查询系统收款人
                String sysSignNum = sysBaseAPI.querySysSignNum();
                List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()));
                if (!CollectionUtils.isEmpty(orderProductList)){
                    Map<String, Long> signNumAmountMap = new HashMap<>();
                    for (CmShopOrderProduct cmShopOrderProduct : orderProductList) {
                        Long supplierMoney = convertYuanToCents(cmShopOrderProduct.getSupplierMoney());
                        Long sysMoney  = convertYuanToCents(cmShopOrderProduct.getSysMoney());
                        boolean bothEmpty = isNullOrZero(supplierMoney) && isNullOrZero(sysMoney);
                        if (bothEmpty){
                            Long payAmountCent = convertYuanToCents(cmShopOrderProduct.getTotalPayPrice());
                            supplierMoney = payAmountCent;
                            sysMoney  = 0L;
                        }
                        if (oConvertUtils.isNotEmpty(sysSignNum)) {
                            CmShopProduct shopProduct = productService.getById(cmShopOrderProduct.getProductId());
                            CmShopSupplier supplier = supplierService.getById(shopProduct.getSupplierId());
                            if (oConvertUtils.isNotEmpty(supplier)){
                                // 商户收款人
                                signNumAmountMap.merge(supplier.getSignNum(), supplierMoney, Long::sum);
                                // 平台收款人
                                signNumAmountMap.merge(sysSignNum, sysMoney, Long::sum);
                            }
                        } else {
                            Long totalAmount = supplierMoney + sysMoney;
                            signNumAmountMap.merge(shopSupplier.getSignNum(), totalAmount, Long::sum);
                        }
                    }
                    for (Map.Entry<String, Long> entry : signNumAmountMap.entrySet()) {
                        if (entry.getValue() != null && entry.getValue() > 0) {
                            JSONObject receiver = new JSONObject();
                            receiver.put("signNum", entry.getKey());
                            receiver.put("amount", entry.getValue());
                            receiverJson.add(receiver);
                        }
                    }
                }
            }
        }

        CmShopUser shopUser = shopUserService.getById(sysUser.getId());
        CmShopOrder order = baseMapper.selectOne(new LambdaQueryWrapper<CmShopOrder>()
                .eq(CmShopOrder::getId, orderIds.get(0))
                .eq(CmShopOrder::getUserId, shopUser.getId())
                .eq(CmShopOrder::getPayStatus,ShopConstant.PAY_STATUS_WFG)
                .eq(CmShopOrder::getOrderStatus, ORDER_STATUS_JXZ));

        // 组装担保消费参数
        CmGuaranteeConsumeParam param = new CmGuaranteeConsumeParam();
        // 商户会员编号-付款人
        param.setSignNum(shopUser.getId());
        // 订单金额
        param.setOrderAmount(convertYuanToCents(orderPrice));
        // 支付金额
        param.setPayAmount(convertYuanToCents(payPrice));
        // 营销金额
        param.setPromotionAmount(0L);
//        param.setReqsUrl("http://www.baidu.com");
        param.setRespUrl(shopConfigService.getConfigByType("guarantee_consume_callback_url").getContext());
        param.setOrderValidTime(order.getPayEndTime());
        param.setGoodsType("1");
        // 商户商品编号
//        param.setBizGoodsNo("bizGoodsNo123456");
        // 商品名称
        param.setGoodsName("商品订单购买");
        // 商品描述
//        param.setGoodsDesc("苹果手机壳描述...");
        //摘要（透传渠道）
//        param.setSummary("摘要");
        // 支付模式
        JSONObject payModeJson = new JSONObject();
        JSONObject scanWeixinObj = new JSONObject();
        scanWeixinObj.put("vspCusid", "");
        payModeJson.put("SCAN_WEIXIN", scanWeixinObj);
        param.setPayMode(payModeJson);
        param.setReceiverList(receiverJson);
        return param;
    }

    @Override
    public CmGuaranteeConsumeParam buildGuaranteeConsumeOffline(CmGuaranteeConsumeOffline consumeOffline) {
        BigDecimal payPrice = consumeOffline.getPayPrice();
        CmShopSupplier supplier = supplierService.getOne(new LambdaQueryWrapper<CmShopSupplier>().eq(CmShopSupplier::getSignNum, consumeOffline.getSignNum()));
        if (oConvertUtils.isEmpty(supplier)){
            throw new RuntimeException("商户不存在");
        }
        // 收款人列表
        List<JSONObject> receiverJson = new ArrayList<>();
        if (ShopConstant.DISTRIBUTION_FLAG_YES.equals(consumeOffline.getFlag())) {
            // 二八分账
            // 商户收款人
            JSONObject merchantReceiver = new JSONObject();
            merchantReceiver.put("signNum", supplier.getSignNum());
            merchantReceiver.put("amount", convertYuanToCents(payPrice.multiply(new BigDecimal("0.8"))));
            receiverJson.add(merchantReceiver);
            // 平台收款人
            JSONObject platformReceiver = new JSONObject();
            platformReceiver.put("signNum", sysBaseAPI.querySysSignNum());
            platformReceiver.put("amount", convertYuanToCents(payPrice.multiply(new BigDecimal("0.2"))));
            receiverJson.add(platformReceiver);
        } else {
            JSONObject receiver = new JSONObject();
            receiver.put("signNum", supplier.getSignNum());
            receiver.put("amount", convertYuanToCents(payPrice));
            receiverJson.add(receiver);
        }

        // 组装担保消费参数
        CmGuaranteeConsumeParam param = new CmGuaranteeConsumeParam();
        // 商户会员编号-付款人
        param.setSignNum(UUID.randomUUID().toString());
        // 订单金额
        param.setOrderAmount(convertYuanToCents(payPrice));
        param.setRespUrl("http://test.allinpay.com/open/testNotify");
        param.setGoodsType("2");
        // 支付金额
        param.setPayAmount(convertYuanToCents(payPrice));
        // 营销金额
        param.setPromotionAmount(0L);
        // 商户商品编号
//        param.setBizGoodsNo("bizGoodsNo123456");
        // 商品名称
//        param.setGoodsName("苹果手机壳");
        // 商品描述
//        param.setGoodsDesc("苹果手机壳描述...");
        //摘要（透传渠道）
//        param.setSummary("摘要");
        // 支付模式
        JSONObject payModeJson = new JSONObject();
        JSONObject scanWeixinObj = new JSONObject();
        scanWeixinObj.put("vspCusid", "");
        payModeJson.put("SCAN_WEIXIN", scanWeixinObj);
        param.setPayMode(payModeJson);
        param.setReceiverList(receiverJson);
        return param;
    }

    @Override
    public void guaranteeConsumeNotify(String messageBody) {
        JSONObject param = JSON.parseObject(messageBody);
        String orderStatus = param.getJSONObject("bizData").get("result").toString();
        if ("1".equals(orderStatus)){
            CmShopOrder order = this.getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getTransactionId, param.getJSONObject("bizData").get("respTraceNum")));
            if (oConvertUtils.isNotEmpty(order)){
                // 更新订单状态
                CmShopOrder updateOrder = new CmShopOrder();
                updateOrder.setId(order.getId());
                updateOrder.setPayStatus(ShopConstant.PAY_STATUS_YFG);
                updateOrder.setPayTime(DateUtils.now());
                updateOrder.setPayType(ShopConstant.PAT_TYPE_WX);
                //自提更新状态为待取货
                if (ShopConstant.DELIVERY_SMZT.equals(order.getDeliveryType())) {
                    updateOrder.setDeliveryStatus(ShopConstant.DELIVERY_STATUS_YFH);
                }
                updateById(updateOrder);
                // 累积用户总消费金额
                setIncPayMoney(order.getUserId(), order.getId());
            }
        }
    }

    /**
     * 储值卡支付结果处理
     * @param messageBody 回调消息体
     * @return 处理结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean prepaidCardPayResultHandle(String messageBody) {
        log.info("余额支付结果处理，消息体：{}", messageBody);
        try {
            // 解析充值成功的参数
            JSONObject param = JSON.parseObject(messageBody);
            JSONObject bizData = param.getJSONObject("bizData");
            PrepaidCardPayResultVo prepaidCardPayResultVo = JSON.parseObject(bizData.toJSONString(), PrepaidCardPayResultVo.class);
            String result = prepaidCardPayResultVo.getResult();
            // 核销成功的处理逻辑
            if ("1".equals(result)) {
                String respTraceNum = prepaidCardPayResultVo.getRespTraceNum();
                // 获取订单信息
                CmShopOrder order = this.getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getTransactionId, respTraceNum));
                if (oConvertUtils.isNotEmpty(order)) {
                    // 更新订单状态
                    CmShopOrder updateOrder = new CmShopOrder();
                    updateOrder.setId(order.getId());
                    updateOrder.setPayStatus(ShopConstant.PAY_STATUS_YFG);
                    updateOrder.setPayTime(DateUtils.now());
                    updateOrder.setPayType(ShopConstant.PAT_TYPE_WX);
                    // 自提更新状态为待取货
                    if (ShopConstant.DELIVERY_SMZT.equals(order.getDeliveryType())) {
                        updateOrder.setDeliveryStatus(ShopConstant.DELIVERY_STATUS_YFH);
                    }
                    this.updateById(updateOrder);
                    // 累积用户总消费金额
                    this.setIncPayMoney(order.getUserId(), order.getId());
                    // 获取核销的订单金额 单位 分
                    String orderAmountStr = prepaidCardPayResultVo.getOrderAmount();
                    if (StrUtil.isBlank(orderAmountStr)) {
                        log.error("订单金额为空，交易单号：{}", respTraceNum);
                        throw new RuntimeException("订单金额为空，交易单号：" + respTraceNum);
                    }
                    // ========== 核心逻辑：更新用户表中的余额（扣除消费金额） ==========
                    String userId = order.getUserId();
                    CmShopUser user = userService.getById(userId);
                    if (user == null) {
                        log.error("用户不存在，userId：{}，交易单号：{}", userId, respTraceNum);
                        throw new RuntimeException("用户不存在，userId：" + userId);
                    }
                    // 1. 转换订单金额（分 -> 元，与充值逻辑保持一致）
                    long orderAmount = Long.parseLong(orderAmountStr);
                    BigDecimal consumeMoneyInYuan = BigDecimal.valueOf(orderAmount)
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.UNNECESSARY);

                    // 2. 获取用户当前余额，处理空值（默认0）
                    BigDecimal currentBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;

                    // 3. 校验余额是否充足
                    if (currentBalance.compareTo(consumeMoneyInYuan) < 0) {
                        String errorMsg = String.format("用户余额不足，userId：%s，当前余额：%s元，消费金额：%s元，交易单号：%s",
                                userId, currentBalance, consumeMoneyInYuan, respTraceNum);
                        log.error(errorMsg);
                        throw new RuntimeException(errorMsg);
                    }

                    // 4. 计算扣除后的新余额
                    BigDecimal newBalance = currentBalance.subtract(consumeMoneyInYuan);

                    // 5. 保存余额变动记录（与充值逻辑保持一致，记录消费场景）
                    ShopUserBalance balanceRecord = new ShopUserBalance();
                    balanceRecord.setScene(21); // 场景：用户余额消费
                    balanceRecord.setUserId(userId);
                    balanceRecord.setMoney(consumeMoneyInYuan.negate()); // 负值表示扣除
                    balanceRecord.setDescription(String.format(
                            "用户储值卡消费：%s元，订单交易单号：%s，订单ID：%s",
                            consumeMoneyInYuan, respTraceNum, order.getId()
                    ));
                    balanceRecord.setDelFlag(CommonConstant.DEL_FLAG_0);
                    if (!userBalanceService.save(balanceRecord)) {
                        log.error("保存消费余额变动记录失败，userId：{}，订单ID：{}", userId, order.getId());
                        throw new RuntimeException("保存消费余额变动记录失败");
                    }

                    // 6. 更新用户表的余额
                    user.setBalance(newBalance);
                    if (!userService.updateById(user)) {
                        log.error("更新用户消费后余额失败，userId：{}，订单ID：{}", userId, order.getId());
                        throw new RuntimeException("更新用户消费后余额失败");
                    }

                    log.info("余额支付处理成功，userId：{}，消费金额：{}元，剩余余额：{}元，订单ID：{}",
                            userId, consumeMoneyInYuan, newBalance, order.getId());
                } else {
                    log.warn("未查询到订单信息，交易单号：{}", respTraceNum);
                }
            } else {
                String errorMsg = String.format(
                        "余额支付核销失败，result：%s，交易单号：%s",
                        prepaidCardPayResultVo.getResult(),
                        prepaidCardPayResultVo.getRespTraceNum()
                );
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }
            return true;
        } catch (Exception e) {
            log.error("余额支付结果处理异常，消息体：{}", messageBody, e);
            throw new RuntimeException("余额支付结果处理异常：" + e.getMessage(), e);
        }
    }


    @Override
    public void initOrderPay(String orderId, String respTraceNum) {
        CmShopOrder order = this.getById(orderId);
        if (oConvertUtils.isEmpty(order)){
            throw new RuntimeException("订单不存在");
        }
        order.setTransactionId(respTraceNum);
        this.updateById(order);
    }

    @Override
    public void setOrderCouponMoney(List<UserCouponVo> couponList, String couponId, CommonOrderData commonOrderData, List<SupplierBuyVo> supplierData) {
        // 设置默认数据：订单信息
        commonOrderData.setCouponId("0");
        commonOrderData.setCouponMoney(BigDecimal.ZERO);

        // 如果没有可用的优惠券，直接返回
        if (oConvertUtils.isEmpty(couponId) || couponList.size() == 0) {
            return;
        }

        // 获取优惠券信息
        UserCouponVo couponInfo = null;
        for (UserCouponVo coupon : couponList) {
            if (coupon.getCouponId().equals(couponId)) {
                couponInfo = coupon;
                break;
            }
        }
        if (couponInfo == null) {
            return;
        }

        // 计算订单商品优惠券抵扣金额
        if (couponInfo.getCouponType().equals(ShopConstant.COUPON_TYPE_JMJ)) {
            // 满减券
            commonOrderData.setCouponMoney(couponInfo.getReducePrice());
        } else {
            // 折扣券
            BigDecimal actualReducedMoney = supplierData.get(0).getOrderData().getOrderTotalPrice();
            BigDecimal discountRate = new BigDecimal(couponInfo.getDiscount()).divide(new BigDecimal(100), 2, RoundingMode.DOWN);
            BigDecimal couponMoney = actualReducedMoney.multiply(discountRate).setScale(2, RoundingMode.DOWN);
            commonOrderData.setCouponMoney(actualReducedMoney.subtract(couponMoney));
        }

        // 记录订单优惠券信息
        commonOrderData.setCouponId(couponId);
    }

    @Override
    public void setOrderGrade(SupplierBuyVo supplier, CmShopUser user) {
        // 设置默认数据
        for (ProductBuyVo product : supplier.getProductList()) {
            product.setIsUserGrade(false);
            product.setGradeRatio(BigDecimal.ZERO);
            product.setGradeProductPrice(BigDecimal.ZERO);
            product.setGradeTotalMoney(BigDecimal.ZERO);
        }
        // 是否开启会员等级折扣(在积分设置获取)
        if (ShopConstant.IS_ENABLE_GRADE_N.equals(supplier.getProductList().get(0).getIsEnableGrade())) {
            return;
        }
        // 计算抵扣金额
        for (ProductBuyVo product : supplier.getProductList()) {
            BigDecimal discountRatio = null;
            int aloneGradeType = 10;
            // 商品单独设置了会员折扣
            com.alibaba.fastjson.JSONObject aloneGradeEquity = JSON.parseObject(product.getAloneGradeEquity());
            if (product.getIsAloneGrade() == "1" && org.apache.commons.lang3.StringUtils.isNotEmpty(aloneGradeEquity.getString("" + user.getGradeId()))) {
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
                discountRatio = BigDecimal.valueOf(grade.getEquity()).multiply(new BigDecimal("0.01"));
            }
            BigDecimal gradeTotalPrice = null;
            BigDecimal gradeProductPrice = null;
            if (discountRatio.compareTo(BigDecimal.ONE) < 0) {
                // 会员折扣后的商品总金额
                if (aloneGradeType == 20) {
                    gradeTotalPrice = aloneGradeEquity.getBigDecimal("" + user.getGradeId()).multiply(new BigDecimal(product.getTotalNum()));
                    gradeProductPrice = aloneGradeEquity.getBigDecimal("" + user.getGradeId());
                } else {
                    gradeTotalPrice = product.getTotalPrice().multiply(discountRatio).setScale(2,RoundingMode.UP);
                    if (gradeTotalPrice.compareTo(BigDecimal.ZERO) < 0) {
                        gradeTotalPrice = BigDecimal.ZERO;
                    }
                    gradeProductPrice = product.getTotalPrice().multiply(discountRatio).setScale(2,RoundingMode.UP);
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

    private String createOrderInfo(OrderCreateParam params) {
        // 保存订单主表
        CmShopOrder order = new CmShopOrder();
        BeanUtils.copyProperties(params.getCommonOrderData(), order);
        order.setUserId(params.getUser().getId());
        order.setOrderNo(OrderUtils.geneOrderNo(params.getUser().getId()));
        order.setTotalPrice(params.getCommonOrderData().getOrderTotalPrice());
        order.setPayPrice(params.getCommonOrderData().getOrderPayPrice());
        order.setDeliveryType(params.getOrderBuyParam().getDelivery());
        order.setBuyerRemark(params.getOrderBuyParam().getRemark());
        order.setPointsBonus(params.getCommonOrderData().getPointsBonus());
        order.setExpressPrice(params.getCommonOrderData().getExpressPrice());
        order.setSupplierId(params.getSupplier().getShopSupplierId());
        order.setCouponId(params.getCommonOrderData().getCouponId());
        order.setPaySource(params.getOrderBuyParam().getPaySource());
        order.setInPayType(params.getOrderBuyParam().getPayType());
        order.setSupplierMoney(params.getOrderSupplierMoney());
        order.setSysMoney(params.getOrderSysMoney());
        order.setOrderFlag(params.getOrderFlag());

        // 订单备注
        Map<Integer, OrderBuyParam.StoreData> supplierMap = params.getOrderBuyParam().getSupplier();
        if (MapUtil.isNotEmpty(supplierMap)) {
            OrderBuyParam.StoreData storeData = supplierMap.get(0); // 取第一个供应商的备注
            if (storeData != null && com.alibaba.cloud.commons.lang.StringUtils.isNotEmpty(storeData.getRemark())) {
                order.setBuyerRemark(storeData.getRemark());
            }
        }

        // 自提
        if (ShopConstant.DELIVERY_SMZT.equals(order.getDeliveryType())) {
            if (params.getSupplier().getShopSupplierId() == null) {
                throw new RuntimeException("配送地址不能为空");
            }
            order.setExtractStoreId(params.getSupplier().getShopSupplierId());
        }

        // 积分处理
        if (!params.getOrderBuyParam().getIsUsePoints()) {
            order.setPointsNum(0);
            order.setPointsMoney(new BigDecimal(0));
        }

        // 自动关闭时间
        com.alibaba.fastjson.JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        TradeVo tradeVo = com.alibaba.fastjson.JSONObject.toJavaObject(vo, TradeVo.class);
        int closeDays = tradeVo.getCloseDays();
        int closeType = tradeVo.getCloseType();
        if (closeDays != 0) {
            if (closeType == 1) {
                order.setPayEndTime(DateUtil.offsetDay(new Date(), closeDays).toString());
            } else if (closeType == 2) {
                order.setPayEndTime(DateUtil.offsetHour(new Date(), closeDays).toString());
            } else if (closeType == 3) {
                order.setPayEndTime(DateUtil.offsetMinute(new Date(), closeDays).toString());
            }
        }

        SqlHelper.retBool(baseMapper.insert(order));

        // 保存地址
        if (ShopConstant.DELIVERY_KDPS.equals(order.getDeliveryType())) {
            CmShopOrderAddress address = new CmShopOrderAddress();
            BeanUtils.copyProperties(params.getCommonOrderData().getAddress(), address);
            address.setOrderId(order.getId());
            address.setDelFlag(CommonConstant.DEL_FLAG_0);
            orderAddressService.save(address);
        } else if (ShopConstant.DELIVERY_WMPS.equals(order.getDeliveryType())) {
            CmShopOrderAddress address = new CmShopOrderAddress();
            BeanUtils.copyProperties(params.getCommonOrderData().getAddress(), address);
            address.setOrderId(order.getId());
            address.setDelFlag(CommonConstant.DEL_FLAG_0);
            orderAddressService.save(address);
        }

        // 保存商品
        List<CmShopOrderProduct> list = new ArrayList<>();
        for (ProductBuyVo buyVo : params.getSupplier().getProductList()) {
            CmShopOrderProduct product = new CmShopOrderProduct();
            BeanUtils.copyProperties(buyVo, product);
            BeanUtils.copyProperties(buyVo.getShopSku(), product);
            product.setImageId(buyVo.getShopImage().getImageId());
            product.setUserId(params.getUser().getId());
            product.setOrderId(order.getId());
            product.setDelFlag(CommonConstant.DEL_FLAG_0);
            product.setProductSkuId(buyVo.getShopSku().getId());
            product.setId(null);
            list.add(product);
        }
        orderProductService.saveBatch(list);

        // 更新商品库存 (针对下单减库存的商品)
        List<UpdateProductStockVo> productList = params.getSupplier().getProductList().stream().map(e -> {
            UpdateProductStockVo stockVo = new UpdateProductStockVo();
            BeanUtils.copyProperties(e, stockVo);
            stockVo.setProductId(e.getId());
            return stockVo;
        }).collect(Collectors.toList());
        for (UpdateProductStockVo productStockVo : productList) {
            // 下单减库存
            if (ShopConstant.DEDUCT_STOCK_XDJKC.toString().equals(productStockVo.getDeductStockType())) {
                CmShopProductSku shopSku = productStockVo.getShopSku();
                if (oConvertUtils.isEmpty(shopSku)) {
                    throw new RuntimeException("SKU信息缺失");
                }
                // 检查库存是否充足
                int currentStock = shopSku.getStockNum();
                int orderQuantity = productStockVo.getTotalNum();
                if (shopSku.getStockNum() <= 0 || currentStock < orderQuantity) {
                    throw new RuntimeException("商品库存不足");
                }
                CmShopProductSku productSku = new CmShopProductSku();
                int inventory = currentStock - orderQuantity;
                productSku.setStockNum(inventory);
                productSkuService.update(productSku, new LambdaUpdateWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, productStockVo.getProductId()).eq(CmShopProductSku::getDelFlag, CommonConstant.DEL_FLAG_0));
                // 累计销量
                CmShopProduct product = productService.getById(productStockVo.getProductId());
                CmShopProduct sp = new CmShopProduct();
                Integer salesActual = product.getSalesActual();
                if (oConvertUtils.isEmpty(salesActual)) {
                    salesActual = 0;
                } else {
                    salesActual = salesActual + productStockVo.getTotalNum();
                }
                sp.setId(product.getId());
                sp.setSalesActual(salesActual);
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
        if (params.getCommonOrderData().getIsAllowPoints() && params.getCommonOrderData().getIsUsePoints() && params.getCommonOrderData().getPointsNum() > 0) {
            String description = String.format("用户消费：%s", order.getOrderNo());
            CmShopUser user = userService.getById(params.getUser().getId());
            // 新增积分变动明细
            ShopUserPoints log = new ShopUserPoints();
            log.setUserId(params.getUser().getId());
            log.setValue(-params.getCommonOrderData().getPointsNum());
            log.setDescription(description);
            log.setAppId(user.getAppId());
            log.setDelFlag(CommonConstant.DEL_FLAG_0);
            userPointsService.save(log);
            // 更新用户可用积分
            Integer userPoints = 0;
            if (user.getPoints() + params.getCommonOrderData().getPointsNum() > 0) {
                userPoints = user.getPoints() + params.getCommonOrderData().getPointsNum();
            }
            userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, params.getUser().getId()).set(CmShopUser::getPoints, userPoints));
            // 用户总积分
            if (params.getCommonOrderData().getPointsNum() > 0) {
                CmShopUser su = new CmShopUser();
                su.setId(params.getUser().getId());
                su.setTotalPoints(params.getCommonOrderData().getPointsNum());
                su.setDelFlag(CommonConstant.DEL_FLAG_0);
                userService.updateById(su);
            }
        }
        return order.getId();
    }

    private BigDecimal queryTotalPayPrice(List<String> orderIds, OrderPayVo orderPayVo, LoginUser user) {
        BigDecimal payPrice = BigDecimal.ZERO;
        for (String orderId : orderIds) {
            CmShopOrder order = getOne(new LambdaQueryWrapper<CmShopOrder>().eq(CmShopOrder::getId, orderId).eq(CmShopOrder::getUserId, user.getId()));
            if (oConvertUtils.isEmpty(order)) {
                throw new RuntimeException("用户订单信息不存在");
            }
            // 判断订单状态
            if (!ShopConstant.PAY_STATUS_WFG.equals(order.getPayStatus())) {
                throw new RuntimeException("很抱歉，当前订单不合法，无法支付");
            }
            // 检查是否可以支付
            List<CmShopOrderProduct> shopOrderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, orderId).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
            if (CollectionUtils.isEmpty(shopOrderProductList)) {
                throw new RuntimeException("订单商品信息不存在");
            }
            for (CmShopOrderProduct shopOrderProduct : shopOrderProductList) {
                CmShopProduct shopProduct = productService.queryProductInfoById(shopOrderProduct.getProductId());
                if (oConvertUtils.isEmpty(shopProduct)) {
                    throw new RuntimeException("商品信息不存在");
                }
                // 判断商品是否下架
                if (!ShopConstant.PRODUCT_STATUS_XSZ.equals(shopProduct.getProductStatus())) {
                    throw new RuntimeException(String.format("很抱歉，该商品 [%s] 已下架", shopProduct.getProductName()));
                }
            }
            payPrice = payPrice.add(getById(orderId).getPayPrice());
        }
        return payPrice;
    }

    private BigDecimal paymentByBalance(List<String> orderIds, CmShopUser user, OrderPayVo orderPayParam, BigDecimal payPrice, String tradeNo) {
        if (user.getBalance().compareTo(payPrice) >= 0) {
            JSONObject attach = new JSONObject();
            if (!CollectionUtils.isEmpty(orderIds)) {
                for (String orderId : orderIds) {
                    BigDecimal price = this.getById(orderId).getPayPrice();
                    CmShopOrder cmShopOrder = new CmShopOrder();
                    cmShopOrder.setId(orderId);
                    cmShopOrder.setBalance(price);
                    this.updateById(cmShopOrder);
                }
            }
            PayDataVo data = new PayDataVo();
            attach.put("paySource", orderPayParam.getPaySource());
            data.setAttach(attach);
            orderPayParam.setPayType(OrderPayTypeEnum.BALANCE.getValue());
            //支付成功处理
            onPaySuccess(tradeNo, ShopConstant.PAY_STATUS_WFG, OrderPayTypeEnum.BALANCE.getValue(), data);
            return BigDecimal.ZERO;
        } else {
            BigDecimal onlineMoney = payPrice.subtract(user.getBalance());
            if (!CollectionUtils.isEmpty(orderIds)) {
                for (String orderId : orderIds) {
                    update(new LambdaUpdateWrapper<CmShopOrder>().eq(CmShopOrder::getId, orderId).set(CmShopOrder::getBalance, user.getBalance()).set(CmShopOrder::getPayPrice, onlineMoney));
                }
            }
            throw new RuntimeException("余额不足,请选择其他支付方式");
//            return onlineMoney;
        }
    }

    private Boolean onPaySuccess(String tradeNo, String payStatus, String payType, PayDataVo payData) {
        LambdaQueryWrapper<CmShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmShopOrder::getTradeNo, tradeNo);
        if (oConvertUtils.isNotEmpty(payStatus)) {
            wrapper.eq(CmShopOrder::getPayStatus, payStatus);
        }
        List<CmShopOrder> orderList = list(wrapper);
        if (!CollectionUtils.isEmpty(orderList)) {
            for (CmShopOrder order : orderList) {
                paySuccess(order, payType, payData);
            }
        }
        return true;
    }

    private void paySuccess(CmShopOrder order, String payType, PayDataVo payData) {
        // 更新订单状态
        updateOrderInfo(order, payType, payData);
        // 累积用户总消费金额
        setIncPayMoney(order.getUserId(), order.getId());
        // 记录订单支付信息
        updatePayInfo(order);
    }

    public void setIncPayMoney(String userId, String orderId) {
        List<CmShopOrderProduct> shopOrderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, orderId).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (!CollectionUtils.isEmpty(shopOrderProductList)){
            for (CmShopOrderProduct shopOrderProduct : shopOrderProductList) {
                if (oConvertUtils.isNotEmpty(shopOrderProduct)) {
                    shopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, userId).setSql("`pay_money` = `pay_money` + " + shopOrderProduct.getProductPrice()));
                    //更新商品库存
                    String productId = shopOrderProduct.getProductId();
                    CmShopProduct shopProduct = productService.queryProductInfoById(productId);
                    if (oConvertUtils.isEmpty(shopProduct)) {
                        throw new RuntimeException("商品信息不存在");
                    }
                    //付款减库存
                    if (ShopConstant.DEDUCT_STOCK_FKJKC.toString().equals(shopProduct.getDeductStockType())) {
                        if (oConvertUtils.isEmpty(shopProduct.getShopSku())) {
                            throw new RuntimeException("SKU信息缺失");
                        }
                        // 检查库存是否充足
                        int currentStock = shopProduct.getShopSku().getStockNum();
                        int orderQuantity = shopOrderProduct.getTotalNum();
                        if (shopProduct.getShopSku().getStockNum() <= 0 || currentStock < orderQuantity) {
                            throw new RuntimeException("商品库存不足");
                        }
                        CmShopProductSku productSku = new CmShopProductSku();
                        int inventory = currentStock - orderQuantity;
                        productSku.setStockNum(inventory);
                        productSkuService.update(productSku, new LambdaUpdateWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, productId).eq(CmShopProductSku::getDelFlag, CommonConstant.DEL_FLAG_0));
                        // 累计销量
                        CmShopProduct sp = new CmShopProduct();
                        Integer salesActual = shopProduct.getSalesActual();
                        if (oConvertUtils.isEmpty(salesActual)) {
                            salesActual = 0;
                        } else {
                            salesActual = salesActual + shopOrderProduct.getTotalNum();
                        }
                        sp.setId(shopProduct.getId());
                        sp.setSalesActual(salesActual);
                        productService.updateById(sp);
                    }
                }
            }
        }

    }

    private void updateOrderInfo(CmShopOrder order, String payType, PayDataVo payData) {
        // 整理订单信息
        String paySource = "";
        if (payData.getAttach() != null) {
            paySource = payData.getAttach().getString("paySource");
        }
        CmShopOrder updateOrder = new CmShopOrder();
        updateOrder.setId(order.getId());
        updateOrder.setPayStatus(ShopConstant.PAY_STATUS_YFG);
        updateOrder.setPayTime(DateUtils.now());
        updateOrder.setPaySource(paySource);
        updateOrder.setPayType(payType);
        if (payType == OrderPayTypeEnum.WECHAT.getValue() || payType == OrderPayTypeEnum.ALIPAY.getValue()) {
            updateOrder.setTransactionId(payData.getTransaction_id());
        }
        //自提更新状态为待取货
        if (ShopConstant.DELIVERY_SMZT.equals(order.getDeliveryType())) {
            updateOrder.setDeliveryStatus(ShopConstant.DELIVERY_STATUS_YFH);
        }
        // 更新订单状态
        updateById(updateOrder);
    }

    private void initOrderPay(List<String> orderIds, String tradeNo) {
        if (CollectionUtils.isEmpty(orderIds)) {
            throw new RuntimeException("订单列表不能为空");
        }
        for (String orderId : orderIds) {
            CmShopOrder initOrder = new CmShopOrder();
            initOrder.setId(orderId);
            initOrder.setBalance(BigDecimal.ZERO);
            initOrder.setOnlineMoney(BigDecimal.ZERO);
            initOrder.setTradeNo(tradeNo);
            updateById(initOrder);
        }
    }

    private void updatePayInfo(CmShopOrder order) {
        // 余额支付
        if (order.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            // 更新用户余额
            shopUserService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).setSql("`balance` = `balance` - " + order.getBalance()));
        }
    }

    public Boolean verifyDelivery(String orderId, String orderFlag) {
        CmShopOrder order = getById(orderId);
        if (oConvertUtils.isEmpty(order)){
            throw new RuntimeException("订单不存在");
        }
        if (ShopConstant.SHOP_CATEGORY_SP_FLAG.equals(orderFlag)) {
            if (!ShopConstant.PAY_STATUS_YFG.equals(order.getPayStatus()) || !ShopConstant.DELIVERY_KDPS.equals(order.getDeliveryType()) || !ShopConstant.DELIVERY_STATUS_WFH.equals(order.getDeliveryStatus())) {
                throw new RuntimeException("订单号" + order.getOrderNo() + "不满足发货条件");
            }
        } else if (ShopConstant.SHOP_CATEGORY_CY_FLAG.equals(orderFlag)) {
            if (!ShopConstant.PAY_STATUS_YFG.equals(order.getPayStatus()) || !ShopConstant.DELIVERY_WMPS.equals(order.getDeliveryType()) || !ShopConstant.DELIVERY_STATUS_WFH.equals(order.getDeliveryStatus())) {
                throw new RuntimeException("订单号" + order.getOrderNo() + "不满足发货条件");
            }
        }
        return true;
    }

    private CmShopProductComment initProductComment(CmShopProductComment productComment, CmShopOrder order) {
        String productIds = "";
        List<CmShopOrderProduct> shopOrderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()).eq(CmShopOrderProduct::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (!CollectionUtils.isEmpty(shopOrderProductList)) {
            productIds = shopOrderProductList.stream().map(CmShopOrderProduct::getProductId).collect(Collectors.joining(","));
        }
        productComment.setUserId(order.getUserId());
        productComment.setOrderId(order.getId());
        productComment.setSupplierId(order.getSupplierId());
        productComment.setProductId(productIds);
        if (oConvertUtils.isNotEmpty(productComment.getPicture())) {
            productComment.setIsPicture(ShopConstant.IS_PICTURE_Y);
        }
        if (oConvertUtils.isEmpty(productComment.getContent())) {
            throw new RuntimeException("请输入文字评价");
        }
        productComment.setDelFlag(CommonConstant.DEL_FLAG_0);
        productComment.setStatus(ShopConstant.COMMENT_STATUS_DSH);
        return productComment;
    }

    /**
     * 回退商品库存
     */
    public void backProductStock(List<UpdateProductStockVo> productList, boolean isPayOrder) {
        for (UpdateProductStockVo vo : productList) {
            // 已支付
            if (isPayOrder) {
                if (ShopConstant.STOCK_TYPE_FGJKC.toString().equals(vo.getDeductStockType())) {
                    this.addStock(vo);
                }
            } else {
                if (ShopConstant.STOCK_TYPE_XDJKC.toString().equals(vo.getDeductStockType())) {
                    this.addStock(vo);
                }
            }
        }
    }

    /**
     * 增加库存
     *
     * @param vo
     */
    private void addStock(UpdateProductStockVo vo) {
        // 更新规格库存
        productSkuService.update(new LambdaUpdateWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, vo.getProductId())
                .eq(CmShopProductSku::getId, vo.getSkuSourceId())
                .setSql("`stock_num` = `stock_num` + " + vo.getTotalNum()));
        // 回退累计销量
        CmShopProduct product = productService.getById(vo.getProductId());
        CmShopProduct sp = new CmShopProduct();
        Integer salesActual = product.getSalesActual();
        if (oConvertUtils.isEmpty(salesActual)) {
            salesActual = 0;
        } else {
            salesActual = salesActual - vo.getTotalNum();
        }
        sp.setId(product.getId());
        sp.setSalesActual(salesActual);
        productService.updateById(sp);
    }

    /**
     * 执行订单退款
     */
    public Boolean execute(CmShopOrder order, BigDecimal money, CmShopUser user) {
        // 退款金额，如不指定则默认为订单实付款金额
        if (money == null) {
            money = order.getPayPrice();
        }
        String payType = order.getPayType();
        if (!OrderPayTypeEnum.BALANCE.getValue().equals(payType) && order.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            if (order.getRefundMoney().compareTo(order.getBalance()) < 0) {
                if (order.getRefundMoney().add(money).compareTo(order.getBalance()) > 0) {
                    BigDecimal balance = order.getBalance().subtract(order.getRefundMoney());
                    money = money.subtract(balance);
                    balance(order, balance, user);
                } else {
                    payType = OrderPayTypeEnum.BALANCE.getValue();
                }
            }
        }
        // 1.微信支付退款
        if (OrderPayTypeEnum.WECHAT.getValue().equals(payType)) {
            CmShopApp app = appService.getById(user.getAppId());
            if (app.getWxPayKind() == 2) {
                return refundV2(order, money, user);
            } else {
                return refundV3(order, money, user);
            }
        }
        // 2.余额支付退款
        if (OrderPayTypeEnum.BALANCE.getValue().equals(payType)) {
            return balance(order, money, user);
        }
        // 3.支付宝退款
        if (OrderPayTypeEnum.ALIPAY.getValue().equals(payType)) {
            return alipay(order, money, user);
        }
        return false;
    }

    /**
     * 余额支付退款
     */
    private boolean balance(CmShopOrder order, BigDecimal money, CmShopUser user) {
        // 回退用户余额
        userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, order.getUserId()).setSql("`balance` = `balance` + " + money));
        // 记录日志
        ShopUserBalance log = new ShopUserBalance();
        log.setUserId(order.getUserId());
        log.setMoney(money);
        log.setScene(40);
        log.setDescription(String.format("用户退款：%s", order.getOrderNo()));
        userBalanceService.save(log);
        return true;
    }

    /**
     * 支付宝退款
     */
    private boolean alipay(CmShopOrder order, BigDecimal money, CmShopUser user) {
        try {
            CmShopApp app = appService.getById(user.getAppId());
            AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do",
                    app.getAlipayAppid(), app.getAlipayPrivatekey(), "json", "UTF-8",
                    app.getAlipayPublickey(), "RSA2");
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            JSONObject bizContent = new JSONObject();
            bizContent.put("out_trade_no", order.getTradeNo());
            bizContent.put("refund_amount", money);
            bizContent.put("trade_no", order.getTransactionId());
            bizContent.put("out_request_no", OrderUtils.geneOrderNo(order.getUserId()));
            request.setBizContent(bizContent.toString());
            AlipayTradeRefundResponse response = alipayClient.execute(request);
            return response.isSuccess();
        } catch (Exception e) {
            throw new RuntimeException("支付宝退款失败," + e.getMessage());
        }
    }

    private boolean refundV2(CmShopOrder order, BigDecimal money, CmShopUser user) {
        try {
            this.wxPayService.switchoverTo(wxPayUtils.getConfig(wxPayService, order.getPaySource(), user.getAppId()));
            WxPayRefundRequest request = new WxPayRefundRequest();
            request.setTransactionId(order.getTransactionId());
            request.setTotalFee(order.getOnlineMoney().multiply(new BigDecimal(100)).intValue());
            request.setRefundFee(money.multiply(new BigDecimal(100)).intValue());
            request.setOutRefundNo(OrderUtils.geneOrderNo(order.getUserId()));
            request.setRefundDesc("用户申请取消");
            WxPayRefundResult result = this.wxPayService.refund(request);
            if ("FAIL".equals(result.getReturnCode())) {
                throw new RuntimeException("退款失败return" + result.getReturnMsg());
            }
            if ("FAIL".equals(result.getResultCode())) {
                throw new RuntimeException("退款失败result" + result.getResultCode());
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("微信退款失败" + e.getMessage());
        }
    }

    private boolean refundV3(CmShopOrder order, BigDecimal money, CmShopUser user) {
        try {
            this.wxPayService.switchoverTo(wxPayUtils.getConfig(wxPayService, order.getPaySource(), user.getAppId()));
            WxPayRefundV3Request request = new WxPayRefundV3Request();
            request.setTransactionId(order.getTransactionId());
            request.setOutRefundNo(OrderUtils.geneOrderNo(order.getUserId()));
            // 订单总金额
            BigDecimal payPrice = order.getOnlineMoney();
            WxPayRefundV3Request.Amount am = new WxPayRefundV3Request.Amount();
            am.setTotal(payPrice.multiply(new BigDecimal(100)).intValue());
            am.setRefund(money.multiply(new BigDecimal(100)).intValue());
            am.setCurrency("CNY");
            request.setAmount(am);
            request.setReason("用户申请取消");
            WxPayRefundV3Result result = this.wxPayService.refundV3(request);
            if ("CLOSED".equals(result.getStatus()) || "ABNORMAL".equals(result.getStatus())) {
                throw new RuntimeException("退款失败" + order.getOrderNo());
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException("微信退款失败" + e.getMessage());
        }
    }

    /**
     * 订单完成
     */
    public Boolean complete(List<CmShopOrder> orderList, Integer appId) {
        JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), appId);
        TradeVo tradeVo = JSONObject.toJavaObject(vo, TradeVo.class);
        if (oConvertUtils.isEmpty(tradeVo)) {
            throw new RuntimeException("请先配置交易信息");
        }
        //申请售后天数为0时，不允许申请售后，执行订单结算
        if (tradeVo.getRefundDays() == 0) {
            // 累积用户实际消费金额
            setIncUserData(orderList);
            // 订单id集
            List<String> orderIds = orderList.stream().map(CmShopOrder::getId).collect(Collectors.toList());
            // 将订单设置为已结算
            update(new LambdaUpdateWrapper<CmShopOrder>().in(CmShopOrder::getId, orderIds).set(CmShopOrder::getIsSettled, ShopConstant.ORDER_IS_SETTLED_YJS));
            // 供应商结算
            setIncSupplierMoney(orderList, appId);
        }
        for (CmShopOrder order : orderList) {
            //增加商家销量
            if (oConvertUtils.isNotEmpty(order.getSupplierId())) {
                CmShopSupplier supplier = supplierService.getById(order.getSupplierId());
                supplier.setProductSales(supplier.getProductSales() + 1);
                supplierService.updateById(supplier);
            }
        }
        return true;
    }

    /**
     * 累积用户实际消费金额/赠送积分
     */
    private void setIncUserData(List<CmShopOrder> orderList) {
        // 累计消费金额
        Map<String, BigDecimal> expendMoneyData = new HashMap<>();
        // 计算用户所得积分
        Map<String, Integer> pointsData = new HashMap<>();
        List<ShopUserPoints> logList = new ArrayList<>();
        HashSet<String> gradeUpUserIds = new HashSet<>();
        // 计算并累积实际消费金额(需减去售后退款的金额)
        for (CmShopOrder order : orderList) {
            gradeUpUserIds.add(order.getUserId());
            // 订单实际支付金额
            BigDecimal expendMoney = order.getPayPrice();
            Integer pointsBonus = order.getPointsBonus();
            List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()));
            // 减去订单退款的金额
            for (CmShopOrderProduct product : orderProductList) {
                CmShopOrderRefund refund = orderRefundMapper.selectOne(new LambdaQueryWrapper<CmShopOrderRefund>().eq(CmShopOrderRefund::getOrderId, order.getId()).eq(CmShopOrderRefund::getOrderProductId, product.getId()));
                // 售后类型：退货退款 // 商家审核：已同意
                if (oConvertUtils.isNotEmpty(refund) && ShopConstant.REFUND_TYPE_THTK.equals(refund.getType()) && ShopConstant.REFUND_IS_AGREE_YTY.equals(refund.getIsAgree())) {
                    expendMoney = expendMoney.subtract(refund.getRefundMoney());
                    pointsBonus = pointsBonus - product.getPointsBonus();
                }
            }
            if (expendMoney.compareTo(BigDecimal.ZERO) > 0) {
                if (oConvertUtils.isEmpty(expendMoneyData.get(order.getUserId()))) {
                    expendMoneyData.put(order.getUserId(), expendMoney);
                } else {
                    expendMoneyData.put(order.getUserId(), expendMoneyData.get(order.getUserId()).add(expendMoney));
                }
            }
            if (pointsBonus > 0) {
                // 赠送积分
                if (oConvertUtils.isEmpty(pointsData.get(order.getUserId()))) {
                    pointsData.put(order.getUserId(), pointsBonus);
                } else {
                    pointsData.put(order.getUserId(), pointsData.get(order.getUserId()) + pointsBonus);
                }
                // 积分日志
                ShopUserPoints log = new ShopUserPoints();
                log.setUserId(order.getUserId());
                log.setValue(pointsBonus);
                log.setDescription(String.format("订单赠送：%s", order.getOrderNo()));
                logList.add(log);
            }
        }
        // 累积到会员消费金额
        expendMoneyData.forEach((key, value) -> {
            userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, key).setSql("`expend_money` = `expend_money` + " + value));
        });
        // 累积会员积分
        pointsData.forEach((key, value) -> {
            userService.update(new LambdaUpdateWrapper<CmShopUser>().eq(CmShopUser::getId, key).setSql("`points` = `points` + " + value));
        });
        // 批量增加积分日志
        userPointsService.saveBatch(logList);
    }

    /**
     * 供应商金额=支付金额-运费
     */
    private void setIncSupplierMoney(List<CmShopOrder> orderList, Integer appId) {
        // 计算并累积实际消费金额(需减去售后退款的金额)
        Map<String, BigDecimal> supplierData = new HashMap<>();
        List<CmShopSupplierCapital> supplierCapitalData = new ArrayList<>();
        // 订单结算记录
        List<CmShopOrderSettled> orderSettledData = new ArrayList<>();
        for (CmShopOrder order : orderList) {
            if (oConvertUtils.isEmpty(order.getSupplierId())) {
                continue;
            }
            // 供应价格+运费
            BigDecimal supplierMoney = order.getSupplierMoney();
            BigDecimal sysMoney = order.getSysMoney();
            //实付款
            BigDecimal payPriceMoney = order.getPayPrice();
            //供应商余额提现 = 付款价格x平台抽成比例
            BigDecimal supplierTotalMoney = new BigDecimal(0);
            // B2b模式，如果有参与分销，减去分销的佣金
            BigDecimal refundSupplierMoney = BigDecimal.ZERO;
            BigDecimal refundSysMoney = BigDecimal.ZERO;
            List<CmShopOrderProduct> orderProductList = orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, order.getId()));
            // 减去订单退款的金额
            for (CmShopOrderProduct product : orderProductList) {
                CmShopOrderRefund refund = orderRefundMapper.selectOne(new LambdaQueryWrapper<CmShopOrderRefund>().eq(CmShopOrderRefund::getOrderId, order.getId()).eq(CmShopOrderRefund::getOrderProductId, product.getId()));
                // 售后类型：退货退款 // 商家审核：已同意
                if (oConvertUtils.isNotEmpty(refund) && ShopConstant.REFUND_TYPE_THTK.equals(refund.getType()) && ShopConstant.REFUND_IS_AGREE_YTY.equals(refund.getIsAgree())) {
                    supplierMoney = supplierMoney.subtract(product.getSupplierMoney());
                    sysMoney = sysMoney.subtract(product.getSysMoney());
                    refundSupplierMoney = refundSupplierMoney.add(product.getSupplierMoney());
                    refundSysMoney = refundSysMoney.add(product.getSysMoney());
                }
            }
            if (supplierMoney.compareTo(BigDecimal.ZERO) > 0) {
                JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(), appId);
                StoreVo storeVo = JSONObject.toJavaObject(vo, StoreVo.class);
                if (oConvertUtils.isEmpty(storeVo)) {
                    throw new RuntimeException("请先配置商城信息");
                }
                supplierTotalMoney = payPriceMoney.multiply(BigDecimal.valueOf(1 - (storeVo.getCommissionRate() * 0.01))).setScale(2, RoundingMode.HALF_UP);
                if (oConvertUtils.isEmpty(supplierData.get(order.getSupplierId()))) {
                    supplierData.put(order.getSupplierId(), supplierTotalMoney);
                } else {
                    supplierData.put(order.getSupplierId(), supplierData.get(order.getSupplierId()).add(supplierTotalMoney));
                }
            }
            // 订单结算表
            CmShopOrderSettled orderSettled = new CmShopOrderSettled();
            orderSettled.setOrderId(order.getId());
            orderSettled.setSupplierId(order.getSupplierId());
            orderSettled.setOrderMoney(order.getOrderPrice());
            orderSettled.setPayMoney(order.getPayPrice());
            orderSettled.setExpressMoney(order.getExpressPrice());
            orderSettled.setSupplierMoney(order.getSupplierMoney());
            orderSettled.setRealSupplierMoney(supplierMoney);
            orderSettled.setSysMoney(order.getSysMoney());
            orderSettled.setRealSysMoney(sysMoney);
            orderSettled.setAgentMoney(payPriceMoney.subtract(supplierTotalMoney));
            orderSettled.setRefundMoney(refundSupplierMoney.add(refundSysMoney));
            orderSettled.setRefundSupplierMoney(refundSupplierMoney);
            orderSettled.setRealSysMoney(refundSysMoney);
            orderSettled.setDelFlag(CommonConstant.DEL_FLAG_0);
            orderSettledData.add(orderSettled);

            // 商家结算记录
            CmShopSupplierCapital supplierCapital = new CmShopSupplierCapital();
            supplierCapital.setSupplierId(order.getSupplierId());
            supplierCapital.setMoney(supplierTotalMoney);
            supplierCapital.setDescription("订单结算，订单号：" + order.getOrderNo());
            supplierCapital.setDelFlag(CommonConstant.DEL_FLAG_0);
            supplierCapitalData.add(supplierCapital);
        }
        // 累积到供应商表记录
        supplierData.forEach((key, value) -> {
            if (value.compareTo(BigDecimal.ZERO) >= 0) {
                supplierService.update(new LambdaUpdateWrapper<CmShopSupplier>().eq(CmShopSupplier::getId, key).setSql("`total_money` = `total_money` + " + value + ",`money` = `money` + " + value));
            }
        });
        // 修改平台结算金额
        orderSettledService.saveBatch(orderSettledData);
        // 供应商结算明细金额
        supplierCapitalService.saveBatch(supplierCapitalData);
    }

    private Long convertYuanToCents(BigDecimal yuanAmount) {
        if (yuanAmount == null) {
            return 0L;
        }
        BigDecimal centsAmount = yuanAmount.multiply(new BigDecimal("100"));
        return centsAmount.setScale(0, RoundingMode.HALF_UP).longValue();
    }

    private boolean isNullOrZero(Long value) {
        return value == null || value == 0L;
    }

}
