package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.TicketOrder;

public interface TicketOrderMapper {
     void saveOrder(@Param("ticketOrder") TicketOrder ticketOrder);
}
