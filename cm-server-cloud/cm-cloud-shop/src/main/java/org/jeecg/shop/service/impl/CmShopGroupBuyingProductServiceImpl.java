package org.jeecg.shop.service.impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.f4b6a3.ulid.Ulid;
import com.github.f4b6a3.ulid.UlidCreator;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.refund.RefundService;
import com.wechat.pay.java.service.refund.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
//import org.jeecg.boot.starter.rabbitmq.client.RabbitMqClient;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.base.BaseMap;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.config.WxPayProperties;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.GroupOrderEnum;
import org.jeecg.shop.enums.ProductEnum;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.CmShopGroupBuyingProductMapper;
import org.jeecg.shop.mapper.CmShopGroupMemberMapper;
import org.jeecg.shop.mapper.CmShopGroupOrderMapper;
import org.jeecg.shop.mapper.CmShopUserCouponMapper;
import org.jeecg.shop.params.CmOrderParam;
import org.jeecg.shop.service.ICmShopGroupBuyingProductService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.utils.PayUtils;
import org.jeecg.shop.utils.SettingUtils;
import org.jeecg.shop.vo.CmShopGroupBuyingProductVo;
import org.jeecg.shop.vo.CmShopMyOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Description: 团购商品记录
 * @Author: jeecg-boot
 * @Date: 2025-04-18
 * @Version: V1.0
 */
@Service
@Slf4j
public class CmShopGroupBuyingProductServiceImpl extends ServiceImpl<CmShopGroupBuyingProductMapper, CmShopGroupBuyingProduct> implements ICmShopGroupBuyingProductService {
    // @Autowired
    // @Qualifier("refundService1")
    // private RefundService refundService;
    // @Autowired
    // @Qualifier("merchant1PayService")
    // private JsapiServiceExtension jsapiService;
    // @Autowired
    // @Qualifier("merchant2PayService")
    // private JsapiServiceExtension jsapiService2;
    @Autowired
    private WxPayProperties payProperties;
    // @Autowired
    // @Qualifier("merchant2Properties")
    // private WxPayProperties payProperties2;
    @Resource
    private SettingUtils settingUtils;
    @Resource
    private CmShopGroupBuyingProductMapper shopGroupBuyingProductMapper;
    @Resource
    private CmShopGroupMemberMapper memberMapper;
    @Resource
    private CmShopUserCouponMapper userCouponMapper;
    @Resource
    private CmShopGroupOrderMapper groupOrderMapper;
//    @Resource
//    private RabbitMqClient rabbitMqClient;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private PayUtils payUtils;


    @Override

    public IPage<CmShopGroupBuyingProductVo> list(Page<CmShopGroupBuyingProductVo> page, CmShopGroupBuyingProductVo vo) {

        IPage<CmShopGroupBuyingProductVo> list = shopGroupBuyingProductMapper.list(page, vo);
        List<CmShopGroupBuyingProductVo> records = list.getRecords();
        //
        for (CmShopGroupBuyingProductVo record : records) {
            // 商品类型
            String productType = record.getProductType();
            // 商品id
            String productId = record.getProductId();
            // 旅游商品id
            String tourismProductId = record.getTourismProductId();
            if (ProductEnum.PRODUCT.getType().equals(productType) && StrUtil.isNotBlank(productId)) {
                // 查询商品信息
            } else if (ProductEnum.TOURISM_PRODUCT.getType().equals(productType) && StrUtil.isNotBlank(tourismProductId)) {
                // 查询旅游商品信息
                record.setProductId(tourismProductId);
                record.setProductName(record.getTourismProductName());
                record.setProductSupplierName(record.getTourismProductSupplierName());
                // record.setProductStock(record.getTourismProductStock());
                record.setProductPrice(record.getTourismProductPrice());
            }
        }
        return list;
    }

    @Transactional
    @Override
    public Result<String> add(CmShopGroupBuyingProduct cmShopGroupBuyingProduct) {
        LambdaQueryWrapper<CmShopGroupBuyingProduct> wrapper = new LambdaQueryWrapper<CmShopGroupBuyingProduct>()
                .eq(CmShopGroupBuyingProduct::getProductId, cmShopGroupBuyingProduct.getProductId())
                .eq(CmShopGroupBuyingProduct::getDelFlag, CommonConstant.DEL_FLAG_0);
        long count = this.count(wrapper);
        if (count > 0) {
            return Result.error("添加失败，该商品已存在");
        } else {
            this.save(cmShopGroupBuyingProduct);
            return Result.OK("添加成功！");
        }
    }

    /**
     * 下单
     */
    /*@Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> placeOrder(CmOrderParam param) throws Exception {

        // 校验token令牌
        boolean b = validToken(param.getToken(), param.getAccountSecret(), "createOrder");
        if (!b) {
            return Result.error("操作频繁，请稍后重试");
        }

        String id = param.getId();
        String userId = getUserId();
        Integer num = param.getNum();
        CmShopGroupBuyingProduct buyingProduct = getById(id);

        // 未支付订单自动关闭时间（小时）
        JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        Object o = vo.get("closeDays");
        String closeDays = o.toString();
        int c = Integer.parseInt(closeDays);
        // 支付超时时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime overTime = now.plusHours(c);
        Date date = Date.from(overTime.atZone(ZoneId.systemDefault()).toInstant());

        // 校验限购
        Integer isLimit = buyingProduct.getIsLimit();
        if (isLimit == 1) {
            Integer quota = buyingProduct.getQuota();
            if (quota < num) {
                throw new Exception("购买数量不能超过限购数量");
            }
        }

        // 校验库存
        Integer buyingNum = buyingProduct.getGroupBuyingNum();
        if (buyingNum < num) {
            throw new Exception("库存不足");
        }

        // 扣除优惠卷
        String couponId = param.getCouponId();
        if (StrUtil.isNotBlank(couponId)) {
            int i = userCouponMapper.delete(
                    new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getUserId, userId)
                            .eq(CmShopUserCoupon::getCouponId, couponId)
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0)
            );
            if (i == 0) {
                throw new Exception("优惠卷不存在");
            }
        }

        // 扣除库存
        buyingProduct.setGroupBuyingNum(buyingNum - num);
        updateById(buyingProduct);

        // 生成订单
        CmShopGroupOrder order = new CmShopGroupOrder();
        String orderId = IdUtil.getSnowflakeNextIdStr();
        order.setId(orderId);
        order.setOrderStatus(GroupOrderEnum.INITIATING.getCode());
        order.setGroupBuyingId(id);
        order.setPromoter(userId);
        order.setGroupNumber(buyingProduct.getGroupBuyingPersonNum());
        groupOrderMapper.insert(order);

        // 微信预定单
        String orderNo = System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 15);
        PrepayWithRequestPaymentResponse payResponse = createOrder(param, orderNo);

        // prepay_id
        String packageVal = payResponse.getPackageVal();
        String[] split = packageVal.split("=");
        String prePayId = split.length > 1 ? split[1] : "";

        // 生成拼团成员
        CmShopGroupMember member = new CmShopGroupMember();
        member.setUserId(userId);
        member.setIsPromoter(1);
        member.setGroupOrderId(orderId);
        member.setPurchaseQuantity(num);
        member.setCoupon(StrUtil.isNotBlank(couponId) ? couponId : null);
        member.setPrice(param.getPrice());
        member.setPaymentLimitTime(date);
        member.setPaymentStatus(GroupOrderEnum.UNPAID.getCode());
        member.setOutTradeNo(orderNo);
        member.setPrepayId(prePayId);
        memberMapper.insert(member);

        // 超时自动关闭订单、更新订单状态、参团人员信息
        BaseMap map = new BaseMap();
        map.put("orderId", orderId);
        map.put("memberId", member.getId());
        map.put("couponId", StrUtil.isNotBlank(couponId) ? couponId : null);
        // 创建拼团支付超时队列 order_group_payment_timeout 延迟发送
        rabbitMqClient.sendMessage("order_group_payment_timeout", map,c * 60 * 60 * 1000);

        return Result.ok(payResponse);
    }*/

    /**
     * 订单详情接口
     */
    @Override
    public Result<?> orderDetail(CmOrderParam param) {
        String orderId = param.getOrderId();
        // 查询订单信息
        CmShopGroupOrder order = groupOrderMapper.selectById(orderId);
        // 查询拼单人员信息
        List<CmShopGroupMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<CmShopGroupMember>()
                        .eq(CmShopGroupMember::getGroupOrderId, orderId)
        );
        Map<String, Object> m = new HashMap<>();
        m.put("order", order);
        m.put("member", members);
        return Result.ok(m);
    }

    /**
     * 参加拼单接口
     */
    /*@Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> joinGroup(CmOrderParam param) throws Exception {

        // 校验token令牌
        boolean b = validToken(param.getToken(), param.getAccountSecret(), "createOrder");
        if (!b) {
            return Result.error("操作频繁，请稍后重试");
        }

        String userId = getUserId();
        String orderId = param.getOrderId();
        Integer num = param.getNum();
        String couponId = param.getCouponId();
        Integer price = param.getPrice();

        // 未支付订单自动关闭时间（小时）
        JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        Object o = vo.get("closeDays");
        String closeDays = o.toString();
        int c = Integer.parseInt(closeDays);
        // 支付超时时间
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime overTime = now.plusHours(c);
        Date date = Date.from(overTime.atZone(ZoneId.systemDefault()).toInstant());

        // 校验限购
        CmShopGroupOrder order = groupOrderMapper.selectById(orderId);
        String groupBuyingId = order.getGroupBuyingId();
        CmShopGroupBuyingProduct buyingProduct = getById(groupBuyingId);
        Integer isLimit = buyingProduct.getIsLimit();
        if (isLimit == 1) {
            Integer quota = buyingProduct.getQuota();
            if (quota < num) {
                throw new Exception("购买数量不能超过限购数量");
            }
        }

        // 库存校验
        Integer buyingNum = buyingProduct.getGroupBuyingNum();
        if (buyingNum < num) {
            throw new Exception("库存不足");
        }

        // 扣除优惠卷
        if (StrUtil.isNotBlank(couponId)) {
            int i = userCouponMapper.delete(
                    new LambdaQueryWrapper<CmShopUserCoupon>()
                            .eq(CmShopUserCoupon::getUserId, userId)
                            .eq(CmShopUserCoupon::getCouponId, couponId)
                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_0)
            );
            if (i == 0) {
                throw new Exception("优惠卷不存在");
            }
        }

        // 更新库存
        buyingProduct.setGroupBuyingNum(buyingNum - num);
        updateById(buyingProduct);

        // 微信预定单
        String orderNo = System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 15);
        PrepayWithRequestPaymentResponse payResponse = createOrder(param, orderNo);

        // prepay_id
        String packageVal = payResponse.getPackageVal();
        String[] split = packageVal.split("=");
        String prePayId = split.length > 1 ? split[1] : "";

        // 添加拼单人员
        CmShopGroupMember member = new CmShopGroupMember();
        member.setUserId(userId);
        member.setIsPromoter(0);
        member.setGroupOrderId(orderId);
        member.setPurchaseQuantity(num);
        member.setCoupon(StrUtil.isNotBlank(couponId) ? couponId : null);
        member.setPrice(price);
        member.setPaymentStatus(GroupOrderEnum.UNPAID.getStatus());
        member.setPaymentLimitTime(date);
        member.setOutTradeNo(orderNo);
        member.setPrepayId(prePayId);
        memberMapper.insert(member);

        // 超时自动关闭订单、更新订单状态、参团人员信息
        BaseMap map = new BaseMap();
        map.put("orderId", orderId);
        map.put("memberId", member.getId());
        map.put("couponId", StrUtil.isNotBlank(couponId) ? couponId : null);
        // 参团人员超时队列 join_group_payment_timeout 延迟发送
        rabbitMqClient.sendMessage("join_group_payment_timeout", map,c * 60 * 60 * 1000);

        // return Result.ok("下单成功！");
        return Result.ok(payResponse);
    }*/

    /**
     * 调起支付接口
     * openid、memberId、accountSecret、token
     */
    /*@Override
    public Result<?> payment(CmOrderParam param) throws Exception {

        // 校验token令牌
        boolean b = validToken(param.getToken(), param.getAccountSecret(), "createOrder");
        if (!b) {
            return Result.error("操作频繁，请稍后重试");
        }

        String memberId = param.getMemberId();
        CmShopGroupMember member = memberMapper.selectById(memberId);
        String outTradeNo = member.getOutTradeNo();
        // 判断商户订单状态
        Date limitTime = member.getPaymentLimitTime();
        Date date = new Date();
        if (date.after(limitTime)) {
            return Result.error("订单已过期");
        }

        // 查询微信订单状态
        Transaction orderInfo = payUtils.queryOrderInfo(outTradeNo, null);
        Transaction.TradeStateEnum tradeState = orderInfo.getTradeState();

        if (Transaction.TradeStateEnum.NOTPAY != tradeState) {
            throw new Exception("订单已支付或关闭，无法重新生成支付凭证");
        } else {
            // 重新生成商户订单号，重新下单
            String orderNo = System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 15);
            CmShopProduct product = memberMapper.getProductByMemberId(memberId);
            param.setPrice(member.getPrice());
            param.setGoodsName(product.getProductName());
            PrepayWithRequestPaymentResponse payResponse = createOrder(param, orderNo);

            // prepay_id
            String packageVal = payResponse.getPackageVal();
            String[] split = packageVal.split("=");
            String prePayId = split.length > 1 ? split[1] : "";

            // 更新订单信息
            member.setOutTradeNo(orderNo);
            member.setPrepayId(prePayId);
            memberMapper.updateById(member);

            return Result.ok(payResponse);
        }

    }*/

    /**
     * 微信退款回调接口
     */
    @Override
    public Object wxRefundCallBack(String requestBody, String serial, String signature, String timestamp, String nonce) {

        // 构建请求参数
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serial)
                .nonce(nonce)
                .signature(signature)
                .timestamp(timestamp)
                .body(requestBody)
                .build();

        // 构建解析器
        NotificationConfig config = new RSAAutoCertificateConfig.Builder()
                .merchantId("your_merchant_id")
                .privateKey("-----BEGIN PRIVATE KEY-----\nYOUR_PRIVATE_KEY\n-----END PRIVATE KEY-----")
                .merchantSerialNumber("your_merchant_serial_number")
                .apiV3Key("your_api_v3_key")
                .build();

        NotificationParser parser = new NotificationParser(config);

        try {
            // 解析并验证通知
            RefundNotification notification = parser.parse(requestParam, RefundNotification.class);

            // 处理业务逻辑
            // processRefund(notification);
            System.out.println("商户订单号: " + notification.getOutTradeNo());
            System.out.println("微信支付订单号: " + notification.getTransactionId());
            System.out.println("商户退款单号: " + notification.getOutRefundNo());
            System.out.println("微信退款单号: " + notification.getRefundId());
            System.out.println("退款金额: " + notification.getAmount().getRefund() + "分");
            System.out.println("订单金额: " + notification.getRefundStatus() + "分");
            System.out.println("订单金额: " + notification.getAmount().getTotal() + "分");
            Status refundStatus = notification.getRefundStatus();
            if (Status.SUCCESS == refundStatus) {
                // 退款成功，更新订单状态
            }

            // 返回成功响应（必须返回此格式）
            return "{\"code\": \"SUCCESS\", \"message\": \"成功\"}";

        } catch (Exception e) {
            // 处理异常（记录日志等）
            e.printStackTrace();
            return "{\"code\": \"FAIL\", \"message\": \"处理失败\"}";
        }

    }

    /**
     * 我参与的订单
     */
    @Override
    public Result<?> myOrder() {
        String userId = getUserId();
        List<CmShopMyOrderVo> orderList = groupOrderMapper.myOrder(userId);
        return Result.ok(orderList);
    }

    /**
     * 取消订单
     */
   /* @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> cancelOrder(CmOrderParam param) {
        // String userId = getUserId();
        String orderId = param.getOrderId();
        CmShopGroupOrder order = this.groupOrderMapper.selectById(orderId);
        String orderStatus = order.getOrderStatus();
        if (orderStatus.equals(GroupOrderEnum.INPROGRESS.getCode())) {

            // 退款操作
            List<CmShopGroupMember> members = memberMapper.selectList(
                    new LambdaQueryWrapper<CmShopGroupMember>()
                            .eq(CmShopGroupMember::getGroupOrderId, orderId)
                            .eq(CmShopGroupMember::getPaymentStatus, GroupOrderEnum.PAID.getCode())
            );
            for (CmShopGroupMember member : members) {
                String outTradeNo = member.getOutTradeNo();
                // 退款
                CreateRequest request = new CreateRequest();
                // 构建订单金额信息
                AmountReq amountReq = new AmountReq();
                // 退款金额
                Integer price = member.getPrice();
                amountReq.setRefund(Long.valueOf(price));
                // 原订单金额
                amountReq.setTotal(Long.valueOf(price));
                // 货币类型(默认人民币)
                amountReq.setCurrency("CNY");
                request.setAmount(amountReq);
                // 商户退款单号
                Snowflake snowflake = IdUtil.getSnowflake(1, 1);
                // 商户退款单号，唯一
                String refundOrderId = String.valueOf(snowflake.nextId());
                request.setOutRefundNo(refundOrderId);//退款新生成的单号
                // 商户订单号
                request.setOutTradeNo(outTradeNo);//原订单id
                // 退款通知回调地址
                request.setNotifyUrl(payProperties.getRefundNotifyUrl());
                // 退款原因（用户取消）
                request.setReason("cancel");
                Refund refund = refundService.create(request);
                member.setOutRefundNo(refund.getOutRefundNo());
                member.setRefundId(refund.getRefundId());
                member.setPaymentStatus(GroupOrderEnum.CANCEL.getCode());
                memberMapper.updateById(member);
                log.info("===========取消订单退款申请成功");
            }

            // 更新订单状态
            order.setOrderStatus(GroupOrderEnum.CANCELORDER.getCode());
            groupOrderMapper.updateById(order);
            // 关闭订单
            // String promoter = order.getPromoter();
            // payUtils.closeOrder(outTradeNo);
            return Result.ok("取消成功");

        }
        return Result.error("操作异常");
    }*/

    /**
     * 查询订单状态
     */
    // @Override
    // public Result<?> queryOrder(String packageVal) {
    //     CmShopGroupMember member = memberMapper.selectOne(new LambdaQueryWrapper<CmShopGroupMember>().eq(CmShopGroupMember::getPrepayId, packageVal));
    //     Transaction result = payUtils.queryOrderInfo(member.getOutTradeNo(), null);
    //     try {
    //         System.out.println(result.getTradeState());
    //         // todo 支付结果，更新订单状态
    //         return Result.ok(result);
    //     } catch (ServiceException e) {
    //         // API返回失败, 例如ORDER_NOT_EXISTS
    //         System.out.printf("code=[%s], message=[%s]\n", e.getErrorCode(), e.getErrorMessage());
    //         System.out.printf("reponse body=[%s]\n", e.getResponseBody());
    //     }
    //     return Result.ok();
    // }

    /**
     * 支付回调
     */
   /* @Override
    public String wxPayCallBack(HttpServletRequest request) throws IOException {
        log.info("------收到支付回调通知------");
        // 请求头Wechatpay-Signature
        String signature = request.getHeader("Wechatpay-Signature");
        // 请求头Wechatpay-nonce
        String nonce = request.getHeader("Wechatpay-Nonce");
        // 请求头Wechatpay-Timestamp
        String timestamp = request.getHeader("Wechatpay-Timestamp");
        // 微信支付证书序列号
        String serial = request.getHeader("Wechatpay-Serial");
        // 签名方式
        String signType = request.getHeader("Wechatpay-Signature-Type");
        // 构造 RequestParam
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serial)
                .nonce(nonce)
                .signature(signature)
                .timestamp(timestamp)
                .signType(signType)
                .body(PayUtils.getRequestBody(request))
                .build();
        // 初始化 NotificationParser
        NotificationConfig rsaAutoCertificateConfig = new RSAAutoCertificateConfig.Builder()
                .merchantId(payProperties.getMchId())
                .privateKeyFromPath(payProperties.getKeyPath())
                .merchantSerialNumber(payProperties.getMchSerialNo())
                .apiV3Key(payProperties.getApiKey())
                .build();
        NotificationParser parser = new NotificationParser(rsaAutoCertificateConfig);
        // 以支付通知回调为例，验签、解密并转换成 Transaction
        log.info("验签参数：{}", requestParam);
        Transaction transaction = parser.parse(requestParam, Transaction.class);
        log.info("验签成功！-支付回调结果：{}", transaction.toString());

        // 商户订单号
        String outTradeNo = transaction.getOutTradeNo();
        // 微信支付订单号
        String transactionId = transaction.getTransactionId();
        Map<String, Object> returnMap = new HashMap<>(2);
        returnMap.put("code", "FAIL");
        returnMap.put("message", "失败");
        // 主动请求微信查询订单是否支付成功，防止恶意post
        Transaction queryOrderInfo = payUtils.queryOrderInfo(outTradeNo, null);
        if (transaction.getTradeState() != queryOrderInfo.getTradeState()) {
            log.info("内部订单号【{}】,回调状态【{}】与查询状态【{}】不一致，中断订单修改操作!", outTradeNo, transaction.getTradeStateDesc(), queryOrderInfo.getTradeStateDesc());
            return JSONObject.toJSONString(returnMap);
        }
        if (Transaction.TradeStateEnum.SUCCESS != transaction.getTradeState()) {
            log.info("内部订单号【{}】,支付状态【{}】微信支付订单号【{}】支付未成功", outTradeNo, transaction.getTradeStateDesc(), transaction.getTradeStateDesc());
            return JSONObject.toJSONString(returnMap);
        }
        CmShopGroupMember m = memberMapper.selectOne(
                new LambdaQueryWrapper<CmShopGroupMember>()
                        .eq(CmShopGroupMember::getOutTradeNo, outTradeNo)
                        .eq(CmShopGroupMember::getTransactionId, transactionId)
        );
        String orderId = m.getGroupOrderId();
        CmShopGroupOrder groupOrder = groupOrderMapper.selectById(orderId);
        String groupBuyingId = groupOrder.getGroupBuyingId();
        CmShopGroupBuyingProduct product = shopGroupBuyingProductMapper.selectById(groupBuyingId);
        if (1 == m.getIsPromoter()) {
            // 订单创建者
            // 更新订单状态及过期时间
            Integer orderDeadline = product.getOrderDeadline();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime plusMinutes = now.plusMinutes(orderDeadline);
            Date orderDeadlineTime = Date.from(plusMinutes.atZone(ZoneId.systemDefault()).toInstant());
            groupOrder.setExpireTime(orderDeadlineTime);
            groupOrder.setOrderStatus(GroupOrderEnum.INPROGRESS.getCode());
            groupOrderMapper.updateById(groupOrder);
            // 触发延时队列处理订单过期时间
            BaseMap map = new BaseMap();
            map.put("orderId", orderId);
            map.put("memberId", m.getId());
            JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
            Object o = vo.get("closeDays");
            String closeDays = o.toString();
            int c = Integer.parseInt(closeDays);
            rabbitMqClient.sendMessage("order_group_timeout", map,c * 60 * 60 * 1000);
            // 更新子订单信息
            m.setPaymentStatus(GroupOrderEnum.PAID.getCode());
            memberMapper.updateById(m);
        } else {
            // 非创建者
            // 更新子订单状态
            m.setPaymentStatus(GroupOrderEnum.PAID.getCode());
            memberMapper.updateById(m);
            // 判断是否达到参团人数
            Integer groupNumber = groupOrder.getGroupNumber();
            Long l = memberMapper.selectCount(
                    new LambdaQueryWrapper<CmShopGroupMember>().eq(CmShopGroupMember::getGroupOrderId, orderId)
                            .eq(CmShopGroupMember::getPaymentStatus, GroupOrderEnum.PAID.getCode())
            );
            if (l >= groupNumber) {
                // 更新订单状态，拼单完成
                groupOrder.setOrderStatus(GroupOrderEnum.COMPLETED.getCode());
                groupOrderMapper.updateById(groupOrder);
            }
        }

        // 更新订单状态
        CmShopGroupMember member = new CmShopGroupMember();
        member.setOutTradeNo(outTradeNo);
        member.setTransactionId(transactionId);
        member.setPaymentStatus("2");
        memberMapper.updateByOutTradeNo(member);


        // 返回应答
        returnMap.put("code", 200);
        returnMap.put("message", "成功");
        return JSONObject.toJSONString(returnMap);
    }*/

    /**
     * 获取token
     */
    @Override
    public Result<?> getToken(String accountSecret) {
        // 创建或获取ULID生成器实例
        long timestampInMillis = LocalDateTime.now().atZone(ZoneOffset.systemDefault()).toInstant().toEpochMilli();
        Ulid ulid = UlidCreator.getUlid(timestampInMillis);
        String token = ulid.toString();
        // 设置存入 Redis 的 Key
        String key = String.format("idempotent_token:%s:%s:%s", accountSecret, "createOrder", token);
        // 存储 Token 到 Redis，且设置过期时间为5s
        stringRedisTemplate.opsForValue().set(key, accountSecret, 5, TimeUnit.SECONDS);
        return Result.ok(token);
    }

    /**
     * 校验token
     */
    private boolean validToken(String token, String accountSecret, String operatorType) {
        // String key = String.format("idempotent_token:%s:%s:%s", accountSecret, "createOrder", token);
        // String s = stringRedisTemplate.opsForValue().get(key);
        // return s == null;
        // 设置 Lua 脚本
        String script = "if redis.call('get', KEYS[1]) == KEYS[2] then return redis.call('del', KEYS[1]) else return 0 end";
        RedisScript<Long> redisScript = new DefaultRedisScript<>(script, Long.class);
        // 根据 Key 前缀拼接 Key
        String key = String.format("idempotent_token:%s:%s:%s", accountSecret, operatorType, token);
        // 执行 Lua 脚本
        Long result = stringRedisTemplate.execute(redisScript, Arrays.asList(key, operatorType));
        // 根据返回结果判断是否成功成功匹配并删除 Redis 键值对，若果结果不为空和0，则验证通过
        if (result != null && result != 0L) {
            return true;
        }
        return false;
    }

    /**
     * 获取用户id
     */
    private String getUserId() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        return sysUser.getId();
    }

}
