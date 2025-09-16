//package org.jeecg.shop.listener;
//
//import cn.hutool.core.lang.Snowflake;
//import cn.hutool.core.util.IdUtil;
//import cn.hutool.core.util.StrUtil;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.rabbitmq.client.Channel;
//import com.wechat.pay.java.service.refund.RefundService;
//import com.wechat.pay.java.service.refund.model.AmountReq;
//import com.wechat.pay.java.service.refund.model.CreateRequest;
//import com.wechat.pay.java.service.refund.model.Refund;
//import lombok.extern.slf4j.Slf4j;
//import org.jeecg.boot.starter.rabbitmq.core.BaseRabbiMqHandler;
//import org.jeecg.boot.starter.rabbitmq.listenter.MqListener;
//import org.jeecg.common.annotation.RabbitComponent;
//import org.jeecg.common.base.BaseMap;
//import org.jeecg.common.constant.CommonConstant;
//import org.jeecg.shop.config.WxPayProperties;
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
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.messaging.handler.annotation.Header;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.annotation.Resource;
//import java.util.List;
//
//
///**
// * 订单超时处理
// */
//@Slf4j
//@RabbitComponent(value = "orderGroupTimeoutListener")
//public class orderGroupTimeoutListener extends BaseRabbiMqHandler<BaseMap> {
//
//    @Resource
//    private CmShopGroupOrderMapper orderMapper;
//    @Resource
//    private CmShopGroupMemberMapper memberMapper;
//    // @Autowired
//    // @Qualifier("refundService1")
//    // private RefundService refundService;
//    // @Autowired
//    // @Qualifier("merchant1Properties")
//    // private WxPayProperties payProperties;
//    @Autowired
//    private WxPayProperties payProperties;
//    @Resource
//    private PayUtils payUtils;
//    @Resource
//    private CmShopGroupBuyingProductMapper groupBuyingProductMapper;
//    @Resource
//    private CmShopUserCouponMapper userCouponMapper;
//
//    /**
//     * 订单超时业务处理
//     * @param baseMap
//     * @param channel
//     * @param deliveryTag
//     */
//    @RabbitListener(queues = "order_group_timeout")
//    @Transactional(rollbackFor = Exception.class)
//    public void onMessage(BaseMap baseMap, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
//        super.onMessage(baseMap, deliveryTag, channel, new MqListener<BaseMap>() {
//            @Override
//            public void handler(BaseMap map, Channel channel) {
//
//                /*String orderId = map.get("orderId");
//                log.info("订单超时业务处理：orderId:" + orderId );
//
//                CmShopGroupOrder order = orderMapper.selectById(orderId);
//                // 判断订单状态
//                String orderStatus = order.getOrderStatus();
//                if (GroupOrderEnum.COMPLETED.getCode().equals(orderStatus)) {
//                    return;
//                }
//
//                // 修改订单状态
//                order.setOrderStatus(GroupOrderEnum.CANCELORDER.getCode());
//                orderMapper.updateById(order);
//
//                // 申请退款操作
//                // todo 子订单退款同步问题
//                List<CmShopGroupMember> members = memberMapper.selectList(
//                        new LambdaQueryWrapper<CmShopGroupMember>()
//                                .eq(CmShopGroupMember::getGroupOrderId, orderId)
//                                .eq(CmShopGroupMember::getPaymentStatus, GroupOrderEnum.PAID.getCode())
//                );
//
//                for (CmShopGroupMember member : members) {
//                    String outTradeNo = member.getOutTradeNo();
//                    // 退款
//                    CreateRequest request = new CreateRequest();
//                    // 构建订单金额信息
//                    AmountReq amountReq = new AmountReq();
//                    // 退款金额
//                    Integer price = member.getPrice();
//                    amountReq.setRefund(Long.valueOf(price));
//                    // 原订单金额
//                    amountReq.setTotal(Long.valueOf(price));
//                    // 货币类型(默认人民币)
//                    amountReq.setCurrency("CNY");
//                    request.setAmount(amountReq);
//                    // 商户退款单号
//                    Snowflake snowflake = IdUtil.getSnowflake(1, 1);
//                    // 商户退款单号，唯一
//                    String refundOrderId = String.valueOf(snowflake.nextId());
//                    request.setOutRefundNo(refundOrderId);//退款新生成的单号
//                    // 商户订单号
//                    request.setOutTradeNo(outTradeNo);//原订单id
//                    // 退款通知回调地址
//                    request.setNotifyUrl(payProperties.getRefundNotifyUrl());
//                    // 退款原因（拼团超时）
//                    request.setReason("timeout");
//                    // 退款操作
//                    Refund refund = refundService.create(request);
//                    member.setOutRefundNo(refund.getOutRefundNo());
//                    member.setRefundId(refund.getRefundId());
//                    member.setPaymentStatus(GroupOrderEnum.TIMEOUTNOTREFUNDED.getCode());
//                    memberMapper.updateById(member);
//                    log.info("===========退款申请成功");
//                    // try {
//                    //     // 退款逻辑
//                    //     log.info("===========退款申请成功");
//                    //     Refund refund = refundService.create(request);
//                    //     member.setOutRefundNo(refund.getOutRefundNo());
//                    //     member.setRefundId(refund.getRefundId());
//                    //     member.setPaymentStatus(GroupOrderEnum.TIMEOUTNOTREFUNDED.getCode());
//                    //     memberMapper.updateById(member);
//                    //     // return refund;
//                    // } catch (ServiceException e) {
//                    //     log.error("退款申请操作失败，返回码：{},返回信息：{}", e.getErrorCode(), e.getErrorMessage());
//                    //     throw new RuntimeException("退款申请失败", e);
//                    // }
//                    // 更新订单状态
//                    memberMapper.updateById(member);
//                }
//
//                // 关闭未支付订单操作
//                List<CmShopGroupMember> unpaidMembers = memberMapper.selectList(
//                        new LambdaQueryWrapper<CmShopGroupMember>()
//                                .eq(CmShopGroupMember::getGroupOrderId, orderId)
//                                .eq(CmShopGroupMember::getPaymentStatus, GroupOrderEnum.UNPAID.getCode())
//                );
//                for (CmShopGroupMember unpaidMember : unpaidMembers) {
//                    payUtils.closeOrder(unpaidMember.getOutTradeNo());
//                    // 更新订单状态
//                    unpaidMember.setPaymentStatus(GroupOrderEnum.CANCEL.getCode());
//                    memberMapper.updateById(unpaidMember);
//                }
//
//                // 回滚
//                List<CmShopGroupMember> memberBackList = memberMapper.selectList(
//                        new LambdaQueryWrapper<CmShopGroupMember>()
//                                .eq(CmShopGroupMember::getGroupOrderId, orderId)
//                );
//                int productNum = 0;
//                for (CmShopGroupMember member : memberBackList) {
//
//                    productNum += member.getPurchaseQuantity();
//
//                    String couponId = member.getCoupon();
//                    // 优惠卷回滚
//                    if (StrUtil.isNotBlank(couponId)) {
//                        String userId = member.getUserId();
//                        LambdaQueryWrapper<CmShopUserCoupon> wrapper = new LambdaQueryWrapper<CmShopUserCoupon>()
//                                .eq(CmShopUserCoupon::getUserId, userId)
//                                .eq(CmShopUserCoupon::getCouponId, couponId)
//                                .eq(CmShopUserCoupon::getDelFlag, CommonConstant.DEL_FLAG_1);
//                        CmShopUserCoupon coupon = new CmShopUserCoupon();
//                        coupon.setDelFlag(CommonConstant.DEL_FLAG_0);
//                        userCouponMapper.update(coupon, wrapper);
//                    }
//
//                }
//                // 商品库存回滚
//                CmShopGroupBuyingProduct product = groupBuyingProductMapper.selectById(order.getGroupBuyingId());
//                Integer buyingNum = product.getGroupBuyingNum();
//                product.setGroupBuyingNum(buyingNum + productNum);
//                groupBuyingProductMapper.updateById(product);*/
//
//            }
//        });
//    }
//
//}
