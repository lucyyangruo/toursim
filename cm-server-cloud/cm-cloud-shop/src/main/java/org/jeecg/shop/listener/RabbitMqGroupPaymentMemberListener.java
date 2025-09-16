//package org.jeecg.shop.listener;
//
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
//import org.springframework.amqp.rabbit.annotation.RabbitListener;
//import org.springframework.amqp.support.AmqpHeaders;
//import org.springframework.messaging.handler.annotation.Header;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.annotation.Resource;
//
///**
// * 子订单超时处理
// */
//@Slf4j
//@RabbitComponent(value = "RabbitMqGroupPaymentMemberListener")
//public class RabbitMqGroupPaymentMemberListener extends BaseRabbiMqHandler<BaseMap> {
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
//    @RabbitListener(queues = "join_group_payment_timeout")
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(BaseMap baseMap, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
//        super.onMessage(baseMap, deliveryTag, channel, new MqListener<BaseMap>() {
//            @Override
//            public void handler(BaseMap map, Channel channel) {
//
//                /*String orderId = map.get("orderId");
//                String memberId = map.get("memberId");
//                String couponId = map.get("couponId");
//                log.info("参团支付超时业务处理：orderId:" + orderId + ",memberId:" + memberId + ",couponId:" + couponId);
//
//                CmShopGroupOrder order = orderMapper.selectById(orderId);
//                CmShopGroupMember member = memberMapper.selectById(memberId);
//
//                // 获取订单状态
//                Transaction orderInfo = payUtils.queryOrderInfo("outTradeNo", null);
//                Transaction.TradeStateEnum tradeState = orderInfo.getTradeState();
//                if (Transaction.TradeStateEnum.SUCCESS == tradeState) {
//                    return;
//                }
//
//                // 发送关闭订单请求
//                payUtils.closeOrder(member.getOutTradeNo());
//
//                // 订单超时
//                CmShopGroupMember member1 = new CmShopGroupMember();
//                member1.setId(memberId);
//                member1.setPaymentStatus(GroupOrderEnum.TIMEOUT.getCode());
//                memberMapper.updateById(member1);
//                // 优惠券回滚
//                if (StrUtil.isNotBlank(couponId)) {
//                    LambdaQueryWrapper<CmShopUserCoupon> wrapper = new LambdaQueryWrapper<CmShopUserCoupon>()
//                            .eq(CmShopUserCoupon::getUserId, member.getUserId())
//                            .eq(CmShopUserCoupon::getCouponId, couponId)
//                            .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_1);
//                    CmShopUserCoupon coupon = new CmShopUserCoupon();
//                    coupon.setDelFlag(CommonConstant.DEL_FLAG_0);
//                    userCouponMapper.update(coupon, wrapper);
//                }
//                // 商品库存回滚
//                CmShopGroupBuyingProduct product = groupBuyingProductMapper.selectById(order.getGroupBuyingId());
//                Integer buyingNum = product.getGroupBuyingNum();
//                product.setGroupBuyingNum(buyingNum + member.getPurchaseQuantity());
//                groupBuyingProductMapper.updateById(product);*/
//
//            }
//        });
//    }
//
//}
