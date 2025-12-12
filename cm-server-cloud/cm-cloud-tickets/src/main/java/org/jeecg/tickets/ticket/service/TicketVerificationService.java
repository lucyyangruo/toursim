package org.jeecg.tickets.ticket.service;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketVerification;
import org.jeecg.tickets.ticket.enums.TicketCategory;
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
import java.util.List;

@Service
public class TicketVerificationService {
    @Resource
    TicketItemService ticketItemService;
    @Resource
    ScenicTicketService scenicTicketService;
    @Resource
    private TicketVerificationMapper ticketVerificationMapper;

    public Boolean checkTicket(String verificationCode, String scenicId) {
        TicketItem ticketItem = ticketItemService.getTicketByVerificationCode(verificationCode);
        if (ticketItem == null) {
            throw new JeecgBootException("未找到票据");
        }
        switch (TicketCategory.getTicketCategory(ticketItem.getTicketCategory())) {
            case SCENIC:
            case TRAFFIC:
            case SERVICE:
                ScenicTicketView ticketView = scenicTicketService.detail(ticketItem.getTicketCode());
                if (!ticketView.getScenicId().equals(scenicId)) {
                    throw new JeecgBootException("非法的景区");
                }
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
                return verifyTermTicket(ticketItem, verificationCode);
        }
        return false;
    }

    public Boolean verifyTimesTicket(String verificationCode) {
        TicketVerification ticketVerification = ticketVerificationMapper.getVerificationByCodeAndDate(verificationCode, LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        //1、判断剩余次数
        if (ticketVerification == null) {
            throw new JeecgBootException("未找到当日票据");
        }
        if (ticketVerification.getVerificationTimes() > 0) {
            if (ticketVerification.getVerificationTimes() == 1) {
                TicketItem ticketItem = ticketItemService.getTicketByVerificationCode(verificationCode);
                ticketItem.setTicketStatus(TicketItemStatus.INEFFECTIVE.code);
                ticketItemService.update(ticketItem);
            }
            //2、更新剩余次数
            ticketVerificationMapper.reduceOnce(verificationCode);

            return true;
        } else {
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

    public boolean checkHDTicket(String code, TicketType ticketType, String scenicId) {
        TicketItem ticketItem = null;
        switch (ticketType) {
            case QR:
                ticketItem = ticketItemService.getTicketByVerificationCode(code);
                break;
            case ID_CARD:
                if (isOldPerson60(code) ||isChildrenPerson18(code)){
                    return true;
                }
                List<TicketItem> ticketItems = ticketItemService.getTicketByIdentityCode(code, LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                List<ScenicTicketView> views = scenicTicketService.list(scenicId);
                for (TicketItem ticketItem1 : ticketItems) {
                    for (ScenicTicketView scenicTicketView : views) {
                        if (TicketCategory.getTicketCategory(scenicTicketView.getTicketCategory()).equals(TicketCategory.SCENIC)) {
                            if (ticketItem1.getTicketCode().equals(scenicTicketView.getTicketCode())) {
                                ticketItem = ticketItem1;
                            }
                        }
                    }
                }

        }
        if (ticketItem == null) {
            return false;
        }
        switch (TicketCategory.getTicketCategory(ticketItem.getTicketCategory())) {
            case SCENIC:
            case TRAFFIC:
            case SERVICE:
                ScenicTicketView ticketView = scenicTicketService.detail(ticketItem.getTicketCode());
                if (!ticketView.getScenicId().equals(scenicId)) {
                    throw new JeecgBootException("非法的景区");
                }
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
                    return verifyTermTicket(ticketItem, code);
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private boolean isOldPerson60(String code) {
        try {
            String ymd = code.substring(6, 14);
            LocalDate now = LocalDate.now();
            LocalDate ymd1 = LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"));
            return ymd1.plusYears(60).isBefore(now) || ymd1.plusYears(60).isEqual(now);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isChildrenPerson18(String code) {
        try {
            String ymd = code.substring(6, 14);
            LocalDate now = LocalDate.now();

            LocalDate ymd1 = LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"));
            return ymd1.plusYears(18).isAfter(now);
        } catch (Exception e) {
            return false;
        }

    }

    public void save(TicketVerification verification) {
        this.ticketVerificationMapper.save(verification);
    }

    public void updateVerifyCode(String verificationCode, String qrCode) {
        this.ticketVerificationMapper. updateVerifyCode(verificationCode,qrCode);
    }

    public Integer getTimes(String verificationCode) {
        return ticketVerificationMapper.getTimes(verificationCode);
    }
}
