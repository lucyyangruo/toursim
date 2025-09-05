package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopOrderRefund;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.params.CmUserDeliveryParam;
import org.jeecg.shop.vo.OrderRefundDetail;
import org.jeecg.shop.vo.OrderRefundParam;
import org.jeecg.shop.vo.OrderRefundVo;
import org.jeecg.shop.vo.RefundApprovalParam;

import java.math.BigDecimal;

/**
 * @Description: 售后单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
public interface ICmShopOrderRefundService extends IService<CmShopOrderRefund> {

    JSONArray queryOrderRefundStatusType(String orderRefundFlag);

    Boolean applyOrderRefund(JSONObject jsonObject);

    IPage<OrderRefundVo> queryPageList(Integer pageNo,Integer pageSize, CmShopOrderRefund cmShopOrderRefund);

    OrderRefundDetail queryOrderRefundById(String id);

    Boolean audit(RefundApprovalParam approvalParam);

    Boolean delivery(CmUserDeliveryParam userDeliveryParam);

    Result receipt(RefundApprovalParam refundApprovalParam);

    BigDecimal getRefundMoney(String supplierId);

    Boolean cancelApply(String refundId);

    Integer querySupplierRefundOrderStatusType(String supplierId);
}
