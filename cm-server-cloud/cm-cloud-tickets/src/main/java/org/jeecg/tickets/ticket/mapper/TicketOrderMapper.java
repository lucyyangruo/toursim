package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.poi.ss.formula.functions.T;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;

import java.util.List;

public interface TicketOrderMapper {
    void saveOrder(@Param("ticketOrder") TicketOrder ticketOrder);

    TicketOrder getOrderByCode(@Param("orderCode") String orderCode);

    void updateStatus(@Param("ticketOrder") TicketOrder order);

    List<TicketOrder> page(@Param("userId")  String userId,@Param("offset") int offset, @Param("pageSize") Integer pageSize);

    Integer count(@Param("userId")  String userId);

}
