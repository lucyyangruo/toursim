package org.jeecg.tickets.utils;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.Md5Util;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketStub;
import org.jeecg.tickets.ticket.entity.TicketVerification;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.TicketItemStatus;
import org.jeecg.tickets.ticket.enums.VerificationCategory;
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketStubService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.springframework.beans.BeanUtils;

import java.util.UUID;

import static org.jeecg.tickets.utils.safe.TOTP.generateSecretKey;

public class TicketUtil {
    /**
     * 票根代码生成
     */
    public static String genTicketCode(TicketCategory ticketCategory) {
        switch (ticketCategory) {
            case TRAFFIC:
                return "T" + UUID.randomUUID().toString().replaceAll("-", "");
            case SCENIC:
                return "S" + UUID.randomUUID().toString().replaceAll("-", "");
            case SERVICE:
                return "V" + UUID.randomUUID().toString().replaceAll("-", "");
            default:
                throw new JeecgBootException("无效的票务类型");
        }
    }

    /**
     * 实际票码生成
     */
    public static String genVerificationCode(TicketStub ticketStub, String userId) {
        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(ticketStub.getVerificationCategory());
        if (verificationCategory == null) {
            throw new JeecgBootException("无效的校验类型");
        }
        switch (verificationCategory) {
            case ONCE:
            case TIMES:
                return Md5Util.md5Encode(ticketStub.getTicketCode() + userId, "UTF-8");
            case TERM:
                return generateSecretKey(ticketStub.getTicketCode() + userId);
        }
        return null;
    }

    public static void genTicket(TicketOrder order) {
        TicketItem ticketItem = new TicketItem();
        TicketStubService ticketStubService = SpringContextUtils.getBean(TicketStubService.class);
        TicketStub stub = ticketStubService.getStubByCode(order.getTicketCode());
        String verificationCode = genVerificationCode(stub, order.getUserId());
        ticketItem.setTicketStatus(TicketItemStatus.EFFECTIVE.code);
        ticketItem.setTicketCode(order.getTicketCode());
        ticketItem.setUserId(order.getUserId());
        ticketItem.setVerificationDate(order.getVerificationDate());
        ticketItem.setVerificationCode(verificationCode);
        ticketItem.setVerificationCategory(stub.getTicketCategory());
        TicketItemService ticketItemService = SpringContextUtils.getBean(TicketItemService.class);
        ticketItem.setItemId(order.getOrderCode());
        ticketItemService.save(ticketItem);
        TicketVerification verification = new TicketVerification();
        verification.setVerificationDate(order.getVerificationDate());
        verification.setVerificationCode(verificationCode);
        verification.setVerificationTimes(stub.getVerificationTimes());
        TicketVerificationService verificationService = SpringContextUtils.getBean(TicketVerificationService.class);
        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(stub.getVerificationCategory());
        if (verificationCategory == null) {
            throw new JeecgBootException("无效的校验类型");
        }
        switch (verificationCategory) {
            case ONCE:
            case TIMES:
                verificationService.save(verification);
        }
    }
}
