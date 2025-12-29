package org.jeecg.tickets.museum.mapper;


import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.TicketCommand;

import java.util.List;

public interface TicketCommandMapper {

    void save(@Param("ticketCommand") TicketCommand ticketCommand);

    void batchSave(@Param("ticketCommandList")List<TicketCommand> ticketCommandList);

    List<TicketCommand> queryCommandBySnCode(@Param("snCode")String snCode);

    TicketCommand queryById(@Param("commandId") int commandId);

    void batchUpdate(@Param("ticketCommandList")List<TicketCommand> ticketCommandList);
}
