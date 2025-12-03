package org.jeecg.tickets.ticket.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.netsdk.demo.module.LoginModule;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.tickets.config.DaHuaConfig;
import org.jeecg.tickets.lib.DaHuaSDK;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.view.DHProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.List;

@Service
public class TicketItemService {
    @Resource
    private TicketItemMapper ticketItemMapper;
    @Resource
    private DaHuaConfig daHuaConfig;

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

    public void pushTodayTicketsToGates() {
        List<TicketItem> ticketItemList = ticketItemMapper.pushTodayTicketsToGates();
        if (!CollectionUtils.isEmpty(ticketItemList)){
            for (TicketItem ticketItem:ticketItemList) {
                TicketItem item =  new TicketItem();
                item.setTicketName(ticketItem.getUserId());
                item.setUserId(ticketItem.getIdentityCode());
                item.setIdentityCode(ticketItem.getIdentityCode());
                DaHuaSDK.sendTicket(item,new DHProperties("cm.dnsall.cn",52121,"admin","admin123"));
                DaHuaSDK.sendTicket(item,new DHProperties("cm.dnsall.cn",52122,"admin","admin123"));
            }
        }
    }

    public void verifyTickets(String parameter) {
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        DaHuaConfig parsed = JSON.parseObject(parameter, DaHuaConfig.class);
        Boolean b = LoginModule.login(parsed.getIp(), parsed.getPort(), parsed.getUser(), parsed.getPass());
        if (b){
            DaHuaSDK.queryRecordByTime();
            List<String> validUserIds = DaHuaSDK.queryVerifyUserIds();
            if (!validUserIds.isEmpty()) {
                DHUtils.resetSecret();
                DHUtils.deleteUser(String.join(SymbolConstant.COMMA, validUserIds));
                LoginModule.logout();
                DaHuaSDK.clearLastUserIds();
            }
        }
    }

}



