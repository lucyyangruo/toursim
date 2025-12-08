package org.jeecg.tickets.ticket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.enums.OrderStatus;
import org.jeecg.tickets.ticket.enums.TicketItemStatus;
import org.jeecg.tickets.ticket.enums.TicketStatus;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.jeecg.tickets.ticket.mapper.TicketOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TicketOrderService {

    @Resource
    private TicketOrderMapper ticketOrderMapper;
    @Resource
    private TicketItemMapper ticketItemMapper;
    @Resource
    ICmPaymentApi paymentApi;

    public void save(TicketOrder ticketOrder) {

        ticketOrderMapper.saveOrder(ticketOrder);
    }

    public TicketOrder getOrderByCode(String orderCode) {
       return ticketOrderMapper.getOrderByCode(orderCode);
    }

    public void updateStatus(TicketOrder order) {
        ticketOrderMapper.updateStatus(order);
    }

    public Page<TicketOrder> page(String userId, Integer current, Integer pageSize) {
        Page page = new Page(current, pageSize);
        List<TicketOrder> ticketOrders = ticketOrderMapper.page(userId, (current - 1) * pageSize, pageSize);
        Integer count = ticketOrderMapper.count(userId);
        page.setRecords(ticketOrders);
        page.setTotal(count);
        return page;
    }

    public void refundApply(TicketRefundInfo refundInfo) {
        String orderCode = refundInfo.getOrderCode();
        TicketOrder ticketOrder =  ticketOrderMapper.getOrderByCode(orderCode);
        if (ticketOrder == null) {
            throw new JeecgBootException("未找到订单,请确认订单有效");
        }
        if (!OrderStatus.PAY.code.equals(ticketOrder.getOrderStatus())) {
            throw new JeecgBootException("订单状态不符合退款要求");
        }
        List<TicketItem> items = ticketItemMapper.getTicketByOrderCode(orderCode);
        for (TicketItem item : items) {
            if (TicketItemStatus.INEFFECTIVE.code.equals(item.getTicketStatus())) {
                throw new JeecgBootException("票据已使用，无法申请退款");
            }
        }
        ticketOrder.setOrderStatus(OrderStatus.APPLY_REFUND.code);
        ticketOrderMapper.updateStatus(ticketOrder);
    }

    public void refund(TicketRefundInfo refundInfo) {
        String orderCode = refundInfo.getOrderCode();
        TicketOrder ticketOrder =  ticketOrderMapper.getOrderByCode(orderCode);
        if (ticketOrder == null) {
            throw new JeecgBootException("未找到订单,请确认订单有效");
        }
        if (!OrderStatus.APPLY_REFUND.code.equals(ticketOrder.getOrderStatus())) {
            throw new JeecgBootException("订单状态不符合退款要求");
        }
        List<TicketItem> items = ticketItemMapper.getTicketByOrderCode(orderCode);
        for (TicketItem item : items) {
            if (TicketItemStatus.INEFFECTIVE.code.equals(item.getTicketStatus())) {
                throw new JeecgBootException("票据已使用，无法申请退款");
            }
        }
        //TODO 接入退款
        ticketOrder.setOrderStatus(OrderStatus.REFUND.code);
        ticketOrderMapper.updateStatus(ticketOrder);
    }

    public Page refundPage(Integer pageNo, Integer pageSize) {
        Page page = new Page(pageNo, pageSize);
//        List<TicketRefundInfo> ticketOrders = .refundPage((pageNo - 1) * pageSize, pageSize);
//        Integer count = ticketOrderMapper.refundCount();
//        page.setRecords(ticketOrders);
//        page.setTotal(count);
        return page;
    }
}
