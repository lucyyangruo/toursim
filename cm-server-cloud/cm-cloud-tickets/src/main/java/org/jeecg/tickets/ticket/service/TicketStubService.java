package org.jeecg.tickets.ticket.service;

import org.jeecg.tickets.ticket.entity.TicketStub;
import org.jeecg.tickets.ticket.mapper.TicketStubMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TicketStubService {
    @Resource
    private TicketStubMapper ticketStubMapper;
    public void saveStub(TicketStub ticketStub) {
        ticketStubMapper.saveStub(ticketStub);
    }

    public TicketStub getStubByCode(String ticketCode) {
        return ticketStubMapper.getStubByCode(ticketCode);
    }
}
