package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.TicketStub;

public interface TicketStubMapper {
    void saveStub(@Param("ticketStub")TicketStub ticketStub);

    TicketStub getStubByCode(@Param("ticketCode") String ticketCode);
}
