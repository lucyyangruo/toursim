package org.jeecg.tickets.ticket.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang.math.RandomUtils;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.tickets.config.DaHuaConfig;
import org.jeecg.tickets.lib.DaHuaSDK;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.jeecg.tickets.view.DHProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.List;

import static com.netsdk.lib.Utils.getOsPrefix;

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
                item.setUserId(ticketItem.getUserId());
                item.setIdentityCode(ticketItem.getIdentityCode());
                DaHuaSDK.sendTicket(item,new DHProperties("cm.dnsall.cn",52121,"admin","admin123"));
                DaHuaSDK.sendTicket(item,new DHProperties("cm.dnsall.cn",52122,"admin","admin123"));
            }
        }
    }
}



