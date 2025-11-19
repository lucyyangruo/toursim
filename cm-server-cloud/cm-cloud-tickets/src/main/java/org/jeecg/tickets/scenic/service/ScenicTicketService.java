package org.jeecg.tickets.scenic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.mapper.ScenicTicketMapper;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.TicketStub;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.TicketStatus;
import org.jeecg.tickets.ticket.service.TicketStubService;
import org.jeecg.tickets.utils.TicketUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class ScenicTicketService {
    @Resource
    private ScenicTicketMapper scenicTicketMapper;

    @Resource
    private TicketStubService ticketStubService;

    public Page<ScenicTicketView> page(String scenicId, String ticketName, Integer pageNo, Integer pageSize) {
        Page<ScenicTicketView> page = new Page<>(pageNo, pageSize);
        List<ScenicTicketView> scenicTicketViewList = scenicTicketMapper.page(scenicId, ticketName, (pageNo - 1) * pageSize, pageSize);
        Integer count = scenicTicketMapper.count(scenicId, ticketName);
        page.setRecords(scenicTicketViewList);
        page.setTotal(count);
        return page;
    }

    @Transactional
    public void add(ScenicTicketView scenicTicketView) {
        TicketStub ticketStub = new TicketStub();
        ticketStub.setTicketCategory(scenicTicketView.getTicketCategory());
        ticketStub.setTicketCode(TicketUtil.genTicketCode(Objects.requireNonNull(TicketCategory.getTicketCategory(scenicTicketView.getTicketCategory()))));
        ticketStub.setTicketType(scenicTicketView.getTicketType());
        ticketStub.setVerificationChannel(scenicTicketView.getVerificationChannel());
        ticketStub.setVerificationCategory(scenicTicketView.getVerificationCategory());
        ticketStub.setVerificationTimes(scenicTicketView.getVerificationTimes());
        ticketStubService.saveStub(ticketStub);
        ScenicTicket scenicTicket = new ScenicTicket();
        scenicTicket.setTicketCode(ticketStub.getTicketCode());
        scenicTicket.setScenicId(scenicTicketView.getScenicId());
        scenicTicket.setTicketPrice(scenicTicketView.getTicketPrice());
        scenicTicket.setTicketName(scenicTicketView.getTicketName());
        scenicTicket.setTicketSummary(scenicTicketView.getTicketSummary());
        scenicTicket.setStatus(TicketStatus.SALE.code);
        this.scenicTicketMapper.add(scenicTicket);
    }

    public void edit(ScenicTicket scenicTicket) {
        this.scenicTicketMapper.edit(scenicTicket);
    }

    public ScenicTicketView detail(String ticketCode) {
        return this.scenicTicketMapper.detail(ticketCode);
    }

    public List<ScenicTicketView> list(String scenicId) {
      return this.scenicTicketMapper.list(scenicId);
    }
}
