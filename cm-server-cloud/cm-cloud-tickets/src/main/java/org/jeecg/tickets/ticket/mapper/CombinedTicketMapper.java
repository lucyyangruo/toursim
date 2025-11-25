package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.CombinedTicket;
import org.jeecg.tickets.ticket.view.TicketNode;


import java.util.List;

public interface CombinedTicketMapper {

    CombinedTicket getTicketByCode(@Param("ticketCode") String ticketCode);

    List<CombinedTicket> getCombinedTickets(@Param("scenicId") String scenicId);

    List<CombinedTicket> page(@Param("ticketName") String ticketName,@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);

    Integer count(@Param("ticketName") String ticketName);

    void edit(@Param("combinedTicket") CombinedTicket combinedTicket);

    void save(@Param("combinedTicket")  CombinedTicket combinedTicket);

    void switchStatus(@Param("ticketCode") String ticketCode);

    List<TicketNode> allTickets(@Param("ticketName") String ticketName);
}
