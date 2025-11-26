package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.exterior.params.CmGuaranteeConsumeOffline;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.shop.entity.CmShopOrder;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.params.CmMyOrderAppParam;
import org.jeecg.shop.vo.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Description: 订单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-09
 * @Version: V1.0
 */
public interface ICmShopOrderService extends IService<CmShopOrder> {

    String saveShopOrder(JSONObject jsonObject);

    IPage<CmShopOrder> queryPageList(Integer pageNo, Integer pageSize,CmShopOrder cmShopOrder);

    JSONArray queryOrderStatusType(String orderFlag);

    Map<String, Object> shopOrderPay(OrderPayVo orderPayVo, LoginUser sysUser);

    BigDecimal getNoSettledMoney(String supplierId);

    Boolean delivery(Map<String, Object> paramMap);

    Boolean cancelApplyAudit(Map<String, Object> paramMap);

    Boolean receipt(String orderId);

    Boolean evaluate(Map<String, Object> paramMap);

    void scheduled(String... parameter);

    List<String> queryOrderIdbyCategoryIdList(List<String> categoryIdList);

    JSONObject settlement(List<SupplierBuyVo> supplierData, OrderBuyParam orderBuyParam);

    Boolean cancelOrder(String orderId);

    CmShopOrder queryMyOrderInfoById(String orderId,String orderFlag);

    void close();

    List<CmShopOrder> queryMyOrderInfoByIds(List<String> orderIdList, String orderFlag);

    List<CmMyOrderAppVo> queryMyOrderList(CmMyOrderAppParam param);

    Integer queryMyOrderCount(CmMyOrderAppParam param);

    String queryShopOrderFlag(String orderId);

    Boolean updateOrderPrice(String orderId, BigDecimal updatePrice);

    Boolean addOrderRemark(String orderId, String remark);

    Boolean refundEvaluate(CmShopOrder order, BigDecimal money, CmShopUser user);

    JSONObject querySupplierOrderStatusType(String supplierId);

    void setOrderGrade(SupplierBuyVo supplier, CmShopUser user);

    void setOrderCouponMoney(List<UserCouponVo> couponList, String couponId, CommonOrderData commonOrderData, List<SupplierBuyVo> supplierData);

    void setOrderPoints(SupplierBuyVo supplier, CmShopUser user, JSONObject jfVo);

    CmGuaranteeConsumeParam buildGuaranteeConsumeParam(String orderId);

    CmGuaranteeConsumeParam buildGuaranteeConsumeOffline(CmGuaranteeConsumeOffline param);

    void guaranteeConsumeNotify(String messageBody);

    Boolean prepaidCardPayResultHandle(String messageBody);

    void initOrderPay(String orderId, String respTraceNum);
}
