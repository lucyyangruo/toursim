package org.jeecg.tickets.museum.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.jeecg.tickets.museum.entity.TicketCommand;
import org.jeecg.tickets.museum.enums.CommandStatus;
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
        ticketCommand.setState(CommandStatus.UNEXECUTED.code);
        ticketCommand.setRetryNum(0);
        ticketCommandMapper.save(ticketCommand);
    }

    public void batchSave(List<TicketCommand> ticketCommandList){
        for (TicketCommand ticketCommand : ticketCommandList) {
            ticketCommand.setState(CommandStatus.UNEXECUTED.code);
            ticketCommand.setRetryNum(0);
        }
        ticketCommandMapper.batchSave(ticketCommandList);
    }


    public String queryCommandBySnCode(String snCode) {
        List<TicketCommand> ticketCommandList = ticketCommandMapper.queryCommandBySnCode(snCode);
        StringBuilder result = new StringBuilder();
        if (ticketCommandList != null && ticketCommandList.size() > 0) {
            ticketCommandList.forEach(ticketCommand -> {
                Integer commandId = ticketCommand.getCommandId();
                String command = ticketCommand.getCommand();
                String line = "C:" + commandId + ":" + command;
                if (result.length() > 0) {
                    result.append("\n");
                }
                result.append(line);
            });
        }
        return result.toString();
    }

    public TicketCommand queryById(int commandId) {
        return ticketCommandMapper.queryById(commandId);
    }

    public void batchUpdate(List<TicketCommand> ticketCommandList) {
        ticketCommandMapper.batchUpdate(ticketCommandList);
    }
}
