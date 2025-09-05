package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmLiveOrders;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopCoupon;
import org.jeecg.shop.vo.OrderPayVo;
import org.jeecg.shop.vo.PayDataVo;
import org.jeecg.shop.vo.PlaceOrderVo;

import java.util.List;
import java.util.Map;

/**
 * 订单信息
 * @author hanbin
 * @date 2024/9/19 11:15
 */
public interface ICmLiveOrdersService extends IService<CmLiveOrders> {


    IPage<CmLiveOrders> pageList(Page<CmLiveOrders> page, String shopSupplierId);

    /**
     * 服务下单
     * @param placeOrderVo
     * @return String
     * @author hanbin
     * @date 2024/9/19 11:14
     */
    String placeOrder(PlaceOrderVo placeOrderVo);
    JSONObject toPlaceOrder(PlaceOrderVo placeOrderVo);

    /**
     * 订单支付
     * @param orderPayVo
     * @param user
     * @return Map<String,Object>
     * @author hanbin
     * @date 2024/9/20 15:47
     */
    Map<String, Object> orderPay(OrderPayVo orderPayVo, LoginUser user);

    /**
     * 支付成功处理
     * @param tradeNo
     * @param payStatus
     * @param payType
     * @param payData
     * @return Boolean
     * @author hanbin
     * @date 2024/9/27 11:06
     */
    Boolean onPaySuccess(String tradeNo, String payStatus, String payType, PayDataVo payData);

    /**
     * 取消未支付的生活服务订单
     * @param id
     */
    void cancelFzfOrder(String id);
}
