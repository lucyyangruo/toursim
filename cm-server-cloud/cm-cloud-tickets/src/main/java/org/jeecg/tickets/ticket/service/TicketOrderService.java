package org.jeecg.tickets.ticket.service;

import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.mapper.TicketOrderMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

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
}
