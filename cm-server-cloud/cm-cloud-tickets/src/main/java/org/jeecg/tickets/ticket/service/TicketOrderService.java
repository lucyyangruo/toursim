package org.jeecg.tickets.ticket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.mapper.TicketOrderMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TicketOrderService {

    @Resource
    private TicketOrderMapper ticketOrderMapper;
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
}
