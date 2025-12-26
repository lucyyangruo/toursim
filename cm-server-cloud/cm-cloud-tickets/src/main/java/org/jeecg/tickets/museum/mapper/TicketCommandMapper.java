package org.jeecg.tickets.museum.mapper;


import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.TicketCommand;

import java.util.List;

public interface TicketCommandMapper {

    void save(@Param("ticketCommand") TicketCommand ticketCommand);

    void batchSave(@Param("ticketCommandList")List<TicketCommand> ticketCommandList);

}
