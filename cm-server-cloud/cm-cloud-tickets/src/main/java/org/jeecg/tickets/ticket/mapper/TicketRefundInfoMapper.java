package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.view.TicketRefundInfoView;

import java.util.List;

public interface TicketRefundInfoMapper {
    Integer count(@Param("ticketOrder") TicketOrder ticketOrder);

    List<TicketRefundInfoView> page(@Param("ticketOrder") TicketOrder ticketOrder,Integer offset, Integer pageSize);

    void save(@Param("ticketRefundInfo") TicketRefundInfo ticketRefundInfo);
    void update(@Param("ticketRefundInfo") TicketRefundInfo ticketRefundInfo);

    TicketRefundInfo getRefundInfo(@Param("orderCode") String orderCode);

    void done(String orderCode);
}
