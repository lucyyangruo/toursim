package org.jeecg.tickets.museum.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.jeecg.tickets.museum.entity.TicketCommand;
import org.jeecg.tickets.museum.enums.MuseumStatus;
import org.jeecg.tickets.museum.mapper.TicketCommandMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TicketCommandService {
    @Resource
    TicketCommandMapper ticketCommandMapper;

    public void save(TicketCommand ticketCommand) {
        ticketCommand.setState(MuseumStatus.UNEXECUTED.code);
        ticketCommand.setRetryNum(0);
        ticketCommandMapper.save(ticketCommand);
    }

    public void batchSave(List<TicketCommand> ticketCommandList){
        for (TicketCommand ticketCommand : ticketCommandList) {
            ticketCommand.setState(MuseumStatus.UNEXECUTED.code);
            ticketCommand.setRetryNum(0);
        }
        ticketCommandMapper.batchSave(ticketCommandList);
    }



}
