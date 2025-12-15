package org.jeecg.tickets.ticket.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.netsdk.demo.module.LoginModule;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.tickets.config.DaHuaConfig;
import org.jeecg.tickets.lib.DaHuaSDK;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.mapper.CmDhUserWriteOffMapper;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.view.DHProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class TicketItemService {
    @Resource
    private TicketItemMapper ticketItemMapper;
    @Resource
    private CmDhUserWriteOffMapper cmDhUserWriteOffMapper;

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

    public void verifyTickets(String parameter) {
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        DaHuaConfig parsed = JSON.parseObject(parameter, DaHuaConfig.class);
        Boolean b = LoginModule.login(parsed.getIp(), parsed.getPort(), parsed.getUser(), parsed.getPass());
        log.info("大华登录: {}",b);
        if (b){
            DaHuaSDK.queryRecordByTime();
            LoginModule.logout();
        }
    }

    public void clearTodayUnopenedUserList() {
        List<TicketItem> ticketItemList = ticketItemMapper.pushTodayTicketsToGates();
        List<String> validUserIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(ticketItemList)) {
            for (TicketItem ticketItem : ticketItemList) {
                if (null != ticketItem.getIdentityCode()) {
                    String[] split = ticketItem.getIdentityCode().split(SymbolConstant.COMMA);
                    for (String identityCode : split) {
                        validUserIds.add(identityCode);
                    }
                }
            }
            if (!validUserIds.isEmpty()) {
                TicketItem item = new TicketItem();
                item.setUserId(String.join(SymbolConstant.COMMA, validUserIds));
                DaHuaSDK.removeDhUser(item, new DHProperties("cm.dnsall.cn", 52121, "admin", "admin123"));
                DaHuaSDK.removeDhUser(item, new DHProperties("cm.dnsall.cn", 52122, "admin", "admin123"));
            }
        }
    }

    public void verifyTicketsAll() {
        List<String> validUserIds = cmDhUserWriteOffMapper.queryTodayWriteOffUserIdList();
        if (!CollectionUtils.isEmpty(validUserIds)){
            TicketItem item =  new TicketItem();
            item.setUserId(String.join(SymbolConstant.COMMA, validUserIds));
            DaHuaSDK.removeDhUser(item,new DHProperties("cm.dnsall.cn",52121,"admin","admin123"));
            DaHuaSDK.removeDhUser(item,new DHProperties("cm.dnsall.cn",52122,"admin","admin123"));
            cmDhUserWriteOffMapper.deleteBatchIds(validUserIds);
        }
    }

    public void updateVerifyCode(String verificationCode, String qrCode) {
        this.ticketItemMapper.updateVerifyCode(verificationCode,qrCode);
    }
}



