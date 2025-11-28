package org.jeecg.tickets.ticket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import org.jeecg.tickets.ticket.entity.CombinedTicket;

import org.jeecg.tickets.ticket.entity.UnionTicketInfo;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.mapper.CombinedTicketMapper;
import org.jeecg.tickets.ticket.mapper.UnionTicketInfoMapper;
import org.jeecg.tickets.ticket.view.CombinedTicketView;
import org.jeecg.tickets.ticket.view.TicketNode;
import org.jeecg.tickets.utils.TicketUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CombinedTicketService {
    @Resource
    private CombinedTicketMapper combinedTicketMapper;
    @Resource
    private UnionTicketInfoMapper unionTicketInfoMapper;
    public CombinedTicket getTicketByCode(String ticketCode) {
        return combinedTicketMapper.getTicketByCode(ticketCode);
    }
    public List<UnionTicketInfo> getCombinedInfo(String ticketCode) {
        return unionTicketInfoMapper.getCombinedInfo(ticketCode);
    }

    public List<CombinedTicket> getCombinedTickets(String scenicId) {
        return combinedTicketMapper.getCombinedTickets(scenicId);
    }

    public Page<CombinedTicket> page(String ticketName, Integer pageNo, Integer pageSize) {
        Page page = new Page(pageNo, pageSize);
        List<CombinedTicket> ticketItemList = combinedTicketMapper.page(ticketName, (pageNo - 1) * pageSize, pageSize);
        Integer count = combinedTicketMapper.count(ticketName);
        page.setRecords(ticketItemList);
        page.setTotal(count);
        return page;
    }

    public void edit(CombinedTicket combinedTicket) {
        combinedTicketMapper.edit(combinedTicket);
    }
    public void switchStatus(CombinedTicket combinedTicket) {
        combinedTicketMapper.switchStatus(combinedTicket.getTicketCode());
    }
    @Transactional
    public void add(CombinedTicketView combinedTicketView) {
        CombinedTicket combinedTicket = new CombinedTicket();
        combinedTicket.setTicketCode(TicketUtil.genTicketCode(TicketCategory.UNION));
        combinedTicket.setTicketPrice(combinedTicketView.getTicketPrice());
        combinedTicket.setTicketSummary(combinedTicketView.getTicketSummary());
        combinedTicket.setTicketName(combinedTicketView.getTicketName());
        combinedTicketMapper.save(combinedTicket);
        List<UnionTicketInfo> ticketInfos = combinedTicketView.getSubTickets();
        for (UnionTicketInfo unionTicketInfo : ticketInfos) {
            unionTicketInfo.setUnionTicketCode(combinedTicket.getTicketCode());
        }
        unionTicketInfoMapper.batchSave(ticketInfos);
    }
    @Transactional
    public void setSubTickets(CombinedTicketView combinedTicketView) {
        unionTicketInfoMapper.clearCombinedInfo(combinedTicketView.getTicketCode());
        List<UnionTicketInfo> ticketInfos = combinedTicketView.getSubTickets();
        for (UnionTicketInfo unionTicketInfo : ticketInfos) {
            unionTicketInfo.setUnionTicketCode(combinedTicketView.getTicketCode());
        }
        unionTicketInfoMapper.batchSave(ticketInfos);
    }
    public  List<UnionTicketInfo>  getSubTickets(CombinedTicket combinedTicket) {
       return unionTicketInfoMapper.getCombinedInfo(combinedTicket.getTicketCode());
    }

    public List<TicketNode> allTickets(String ticketName) {
        List<TicketNode> ticketNodes = combinedTicketMapper.allTickets(ticketName);
        return ticketNodes;
    }
}
