package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.poi.ss.formula.functions.T;
import org.jeecg.tickets.ticket.entity.TicketOrder;

public interface TicketOrderMapper {
    void saveOrder(@Param("ticketOrder") TicketOrder ticketOrder);

    TicketOrder getOrderByCode(@Param("orderCode") String orderCode);
}
