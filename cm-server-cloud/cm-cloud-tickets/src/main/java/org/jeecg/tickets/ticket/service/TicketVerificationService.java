package org.jeecg.tickets.ticket.service;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketVerification;
import org.jeecg.tickets.ticket.enums.TicketItemStatus;
import org.jeecg.tickets.ticket.enums.TicketType;
import org.jeecg.tickets.ticket.enums.VerificationCategory;
import org.jeecg.tickets.ticket.mapper.TicketVerificationMapper;
import org.jeecg.tickets.utils.safe.TOTP;

import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
public class TicketVerificationService {
    @Resource
    TicketItemService ticketItemService;
    @Resource
    private TicketVerificationMapper ticketVerificationMapper;
    public Boolean checkTicket(String verificationCode) {
        TicketItem ticketItem = ticketItemService.getTicketByVerificationCode(verificationCode);
        if (ticketItem == null){
            throw new JeecgBootException("未找到票据");
        }

        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(ticketItem.getVerificationCategory());
        if (verificationCategory == null) {
            throw new JeecgBootException("无效的校验类型");
        }
        TicketVerificationService ticketVerificationService = SpringContextUtils.getBean(TicketVerificationService.class);
        switch (verificationCategory) {
            case ONCE:
            case TIMES:
                return verifyTimesTicket(ticketItem.getVerificationCode());
            case TERM:
                return verifyTermTicket(ticketItem,verificationCode);
        }
        return false;
    }
    public Boolean verifyTimesTicket(String verificationCode) {
        TicketVerification ticketVerification = ticketVerificationMapper.getVerificationByCodeAndDate(verificationCode, LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        //1、判断剩余次数
        if (ticketVerification == null) {
            throw new JeecgBootException("未找到当日票据");
        }
        if (ticketVerification.getVerificationTimes() >0 ){
            if (ticketVerification.getVerificationTimes() == 1) {
                TicketItem ticketItem = ticketItemService.getTicketByVerificationCode(verificationCode);
                ticketItem.setTicketStatus(TicketItemStatus.INEFFECTIVE.code);
                ticketItemService.update(ticketItem);
            }
            //2、更新剩余次数
            ticketVerificationMapper.reduceOnce(verificationCode);

            return true;
        }else {
            throw new JeecgBootException("票据无可用次数");
        }
    }
    public Boolean verifyTermTicket(TicketItem ticketItem, String verificationCode) {
        String realVerificationCode = TOTP.generateOTP(ticketItem.getVerificationCode());
        if (!verificationCode.equals(realVerificationCode)) {
            throw new JeecgBootException("错误！");
        }
        //1、判断日期是否有核销
        TicketVerification ticketVerification = ticketVerificationMapper.getVerificationByCodeAndDate(verificationCode, LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        if (ticketVerification == null) {
            ticketVerification = new TicketVerification();
            ticketVerification.setVerificationCode(realVerificationCode);
            ticketVerification.setVerificationTimes(0);
            ticketVerification.setVerificationDate(new Date());
            this.ticketVerificationMapper.save(ticketVerification);
            return true;
        }
        return false;
    }

    public boolean checkHDTicket(String code, TicketType ticketType) {
        TicketItem ticketItem = null;
        switch (ticketType) {
            case QR:
                ticketItem = ticketItemService.getTicketByVerificationCode(code);
                if (ticketItem == null){
                    return false;
                }
            case ID_CARD:
                ticketItem = ticketItemService.getTicketByIdentityCode(code);

        }
        if (ticketItem == null){
            return false;
        }

        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(ticketItem.getVerificationCategory());
        if (verificationCategory == null) {
            return false;
        }
        TicketVerificationService ticketVerificationService = SpringContextUtils.getBean(TicketVerificationService.class);
        try {
            switch (verificationCategory) {
                case ONCE:
                case TIMES:
                    return verifyTimesTicket(ticketItem.getVerificationCode());
                case TERM:
                    return verifyTermTicket(ticketItem,code);
            }
        }catch (Exception e){
            return false;
        }
        return false;
    }

    public void save(TicketVerification verification) {
        this.ticketVerificationMapper.save(verification);
    }
}
