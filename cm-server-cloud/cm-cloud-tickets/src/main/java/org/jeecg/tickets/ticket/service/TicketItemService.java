package org.jeecg.tickets.ticket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TicketItemService {
    @Resource
    private TicketItemMapper ticketItemMapper;

    public TicketItem getTicketById(String ticketItemId) {
        return ticketItemMapper.getTicketById(ticketItemId);
    }

    public Page<TicketItem> page(String ticketName, String userId, Integer current, Integer pageSize) {
        Page page = new Page(current, pageSize);
        List<TicketItem> ticketItemList = ticketItemMapper.page(ticketName, userId, (current - 1) * pageSize, pageSize);
        Integer count = ticketItemMapper.count(ticketName, userId);
        page.setRecords(ticketItemList);
        page.setTotal(count);
        return page;
    }

    public TicketItem getTicketByVerificationCode(String verificationCode) {
        return ticketItemMapper.getTicketByVerificationCode(verificationCode);
    }

    public void update(TicketItem ticketItem) {
        ticketItemMapper.update(ticketItem);
    }

    public void save(TicketItem ticketItem) {
        ticketItemMapper.save(ticketItem);
    }

    public List<TicketItem> getTicketByIdentityCode(String code, String date) {
        return ticketItemMapper.getTicketByIdentityCode(code,date);
    }

    public List<TicketItem> getTicketByOrderCode(String orderCode) {
        return ticketItemMapper.getTicketByOrderCode(orderCode);
    }
}
