package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.binarywang.wxpay.exception.WxPayException;
import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopGroupBuyingProduct;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.params.CmOrderParam;
import org.jeecg.shop.vo.CmShopGroupBuyingProductVo;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * @Description: 团购商品记录
 * @Author: jeecg-boot
 * @Date:   2025-04-18
 * @Version: V1.0
 */
public interface ICmShopGroupBuyingProductService extends IService<CmShopGroupBuyingProduct> {

    IPage<CmShopGroupBuyingProductVo> list(Page<CmShopGroupBuyingProductVo> page, CmShopGroupBuyingProductVo vo);

    Result<String> add(CmShopGroupBuyingProduct cmShopGroupBuyingProduct);

    /**
     * 用户下单
     */
//    Result<?> placeOrder(CmOrderParam param) throws Exception;

    /**
     * 订单详情接口
     */
    Result<?> orderDetail(CmOrderParam param);

    /**
     * 参加拼单接口
     */
//    Result<?> joinGroup(CmOrderParam param) throws Exception;

    /**
     * 我参与的订单
     */
    Result<?> myOrder();

    /**
     * 取消订单
     */
    // Result<?> cancelOrder(CmOrderParam param);

    /**
     * 查询订单状态
     */
    // Result<?> queryOrder(String orderId) throws WxPayException;

    /**
     * 微信支付回调
     */
    // String wxPayCallBack(HttpServletRequest request) throws IOException;

    /**
     * 获取token
     */
    Result<?> getToken(String secret);

    /**
     * 调起支付接口
     */
    // Result<?> payment(CmOrderParam param) throws Exception;

    /**
     * 微信退款回调接口
     */
    Object wxRefundCallBack(String requestBody, String serial, String signature, String timestamp, String nonce);


}
