//package org.jeecg.shop.listener;
//
//import cn.hutool.core.util.ObjectUtil;
//import cn.hutool.core.util.StrUtil;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.rabbitmq.client.Channel;
//import com.wechat.pay.java.service.payments.model.Transaction;
//import lombok.extern.slf4j.Slf4j;
//import org.jeecg.boot.starter.rabbitmq.core.BaseRabbiMqHandler;
//import org.jeecg.boot.starter.rabbitmq.listenter.MqListener;
//import org.jeecg.common.annotation.RabbitComponent;
//import org.jeecg.common.base.BaseMap;
//import org.jeecg.common.constant.CommonConstant;
//import org.jeecg.shop.entity.CmShopGroupBuyingProduct;
//import org.jeecg.shop.entity.CmShopGroupMember;
//import org.jeecg.shop.entity.CmShopGroupOrder;
//import org.jeecg.shop.entity.CmShopUserCoupon;
//import org.jeecg.shop.enums.GroupOrderEnum;
//import org.jeecg.shop.mapper.CmShopGroupBuyingProductMapper;
//import org.jeecg.shop.mapper.CmShopGroupMemberMapper;
//import org.jeecg.shop.mapper.CmShopGroupOrderMapper;
//import org.jeecg.shop.mapper.CmShopUserCouponMapper;
//import org.jeecg.shop.utils.PayUtils;
//import org.springframework.amqp.rabbit.annotation.RabbitHandler;
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.amqp.support.AmqpHeaders;
//import org.springframework.messaging.handler.annotation.Header;
//import org.springframework.transaction.annotation.Transactional;
//import javax.annotation.Resource;
//
///**
// * 下单超时处理
// *
// */
//@Slf4j
//@RabbitListener(queues = "order_group_payment_timeout")
//@RabbitComponent(value = "groupPaymentListener")
//public class RabbitMqGroupPaymentListener extends BaseRabbiMqHandler<BaseMap> {
//
//    @Resource
//    private CmShopGroupOrderMapper orderMapper;
//    @Resource
//    private CmShopGroupMemberMapper memberMapper;
//    @Resource
//    private CmShopGroupBuyingProductMapper groupBuyingProductMapper;
//    @Resource
//    private CmShopUserCouponMapper userCouponMapper;
//    @Resource
//    private PayUtils payUtils;
//
//    @RabbitHandler
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(BaseMap baseMap, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
//        super.onMessage(baseMap, deliveryTag, channel, new MqListener<BaseMap>() {
//            @Override
//            public void handler(BaseMap map, Channel channel) {
//
//                /*String orderId = map.get("orderId").toString();
//                String memberId = map.get("memberId").toString();
//                String couponId = map.get("couponId").toString();
//
//                if (ObjectUtil.isEmpty(orderId) || ObjectUtil.isEmpty(memberId)) {
//                    return;
//                }
//
//                // 获取订单状态
//                Transaction orderInfo = payUtils.queryOrderInfo("outTradeNo", null);
//                Transaction.TradeStateEnum tradeState = orderInfo.getTradeState();
//                if (Transaction.TradeStateEnum.SUCCESS == tradeState) {
//                    return;
//                }
//
//                log.info("团购支付超时业务处理：orderId:" + orderId + ",memberId:" + memberId + ",couponId:" + couponId);
//
//                // 发送关闭订单请求
//                CmShopGroupMember member1 = memberMapper.selectById(memberId);
//                payUtils.closeOrder(member1.getOutTradeNo());
//
//                // 处理
//                CmShopGroupOrder shopGroupOrder = orderMapper.selectById(orderId);
//                if (ObjectUtil.isNotEmpty(shopGroupOrder) && GroupOrderEnum.INITIATING.getCode().equals(shopGroupOrder.getOrderStatus())) {
//
//                     CmShopGroupOrder groupOrder = orderMapper.selectById(orderId);
//                     String groupBuyingId = groupOrder.getGroupBuyingId();
//                     CmShopGroupBuyingProduct product = groupBuyingProductMapper.selectById(groupBuyingId);
//
//                    // 订单超时
//                    CmShopGroupOrder order = new CmShopGroupOrder();
//                    order.setId(orderId);
//                    order.setOrderStatus(GroupOrderEnum.CANCELORDER.getCode());
//                    // order.setExpireTime(orderDeadlineTime);
//                    orderMapper.updateById(order);
//                    // 子订单超时
//                    CmShopGroupMember member = new CmShopGroupMember();
//                    member.setId(memberId);
//                    member.setPaymentStatus(GroupOrderEnum.TIMEOUT.getCode());
//                    memberMapper.updateById(member);
//
//                    // 商品库存回滚
//                    Integer buyingNum = product.getGroupBuyingNum();
//                    product.setGroupBuyingNum(buyingNum + member1.getPurchaseQuantity());
//                    groupBuyingProductMapper.updateById(product);
//
//                    // 优惠卷回滚
//                    if (StrUtil.isNotBlank(couponId)) {
//                        String promoter = groupOrder.getPromoter();
//                        LambdaQueryWrapper<CmShopUserCoupon> wrapper = new LambdaQueryWrapper<CmShopUserCoupon>()
//                                .eq(CmShopUserCoupon::getUserId, promoter)
//                                .eq(CmShopUserCoupon::getCouponId, couponId)
//                                .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_1);
//                        CmShopUserCoupon coupon = new CmShopUserCoupon();
//                        coupon.setDelFlag(CommonConstant.DEL_FLAG_0);
//                        userCouponMapper.update(coupon, wrapper);
//                    }
//                }*/
//            }
//        });
//    }
//}
