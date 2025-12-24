package org.jeecg.tickets.ticket.service;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmRefundRequestParam;
import org.jeecg.exterior.response.CmTxResponse;
import org.jeecg.exterior.util.CmTxClient;
import org.jeecg.exterior.vo.CmGuaranteeConsumeVo;
import org.jeecg.tickets.config.PayConfig;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.enums.OrderStatus;
import org.jeecg.tickets.ticket.enums.RefundStatus;
import org.jeecg.tickets.ticket.mapper.TicketOrderMapper;
import org.jeecg.tickets.ticket.mapper.TicketRefundInfoMapper;
import org.jeecg.tickets.ticket.view.TicketRefundInfoView;
import org.springframework.data.repository.util.TxUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TicketRefundInfoService {
    @Resource
    private TicketRefundInfoMapper ticketRefundInfoMapper;
    @Resource
    private TicketOrderMapper ticketOrderMapper;
    @Resource
    private PayConfig paymentConfig;

    public Page<TicketRefundInfoView> page(Integer pageNo, Integer pageSize, TicketOrder ticketOrder) {
        Page page = new Page(pageNo,pageSize);
        Integer count = ticketRefundInfoMapper.count(ticketOrder);
        List<TicketRefundInfoView> records = ticketRefundInfoMapper.page(ticketOrder,(pageNo-1)*pageSize,pageSize);
        page.setRecords(records);
        page.setTotal(count);
        return page;
    }
    public void save(TicketRefundInfo ticketRefundInfo){
        ticketRefundInfoMapper.save(ticketRefundInfo);
    }

    public void rejectRefund(TicketRefundInfo ticketRefundInfo) {
        String orderCode = ticketRefundInfo.getOrderCode();
        TicketOrder ticketOrder =  ticketOrderMapper.getOrderByCode(orderCode);
        if (ticketOrder == null) {
            throw new JeecgBootException("未找到订单,请确认订单有效");
        }
        ticketOrder.setOrderStatus(OrderStatus.REFUND_REJECTED.code);
        ticketOrderMapper.updateStatus(ticketOrder);
        ticketRefundInfo.setRefundStatus(RefundStatus.REJECTED.code);
        ticketRefundInfoMapper.update(ticketRefundInfo);
    }
    @Transactional
    public void doRefund(TicketRefundInfo ticketRefundInfo) {
        String orderCode = ticketRefundInfo.getOrderCode();
        Integer refundAmount = ticketRefundInfo.getRefundAmount();
        ticketRefundInfo = ticketRefundInfoMapper.getRefundInfo(orderCode);
        TicketOrder ticketOrder =  ticketOrderMapper.getOrderByCode(orderCode);
        if (ticketOrder == null) {
            throw new JeecgBootException("未找到订单,请确认订单有效");
        }
        if (!OrderStatus.APPLY_REFUND.code.equals(ticketOrder.getOrderStatus())) {
            throw new JeecgBootException("订单状态不符合退款要求");
        }
        if ((refundAmount == null ||refundAmount == 0 ) && ticketRefundInfo.getRefundAmount() == 0) {
            throw  new JeecgBootException("请手动指定退款金额");
        }
        //TODO 接入退款
        if (ticketOrder.getTraceCode() == null){
            throw new JeecgBootException("订单流水异常");
        }
        CmRefundRequestParam param = new CmRefundRequestParam();
        param.setReqTraceNum(orderCode+"_1");
        param.setOrgRespTraceNum(ticketOrder.getTraceCode());

        param.setOrderAmount(refundAmount == null?ticketRefundInfo.getRefundAmount().longValue():refundAmount);
        param.setRespUrl("https://ly.shuzhishehui.cn/ticket_server/api/refundStatus");
        refundPayment(param);
        ticketOrder.setOrderStatus(OrderStatus.REFUND.code);
        ticketOrderMapper.updateStatus(ticketOrder);
        ticketRefundInfo.setRefundStatus(RefundStatus.REFUNDING.code);
        ticketRefundInfo.setRefundAmount(refundAmount);
        ticketRefundInfoMapper.update(ticketRefundInfo);
    }

    private CmGuaranteeConsumeVo refundPayment( CmRefundRequestParam param) {
        try {
            CmPaymentConfig config = BeanUtil.copyProperties(paymentConfig, CmPaymentConfig.class);
            CmTxClient txClient = new CmTxClient(config);
            CmTxResponse txResponse = txClient.sendRequest("2294", (JSONObject) JSON.toJSON(param), "https://ibsapi.allinpay.com/yst-service-api/tx/handle");
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())) {
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmGuaranteeConsumeVo.class);
        } catch (Exception e) {
            throw new RuntimeException("退款失败: " + e.getMessage());
        }
    }


    public TicketRefundInfo getRefundInfo(String orderCode) {
       return ticketRefundInfoMapper.getRefundInfo(orderCode);
    }

    public void done(String orderCode) {
        ticketRefundInfoMapper.done(orderCode);
    }
}
