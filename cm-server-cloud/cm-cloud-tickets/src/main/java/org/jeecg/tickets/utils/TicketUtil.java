package org.jeecg.tickets.utils;

import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.Md5Util;
import org.jeecg.tickets.ticket.entity.TicketStub;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.VerificationCategory;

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
    public static String genVerificationCode(TicketStub ticketStub, LoginUser loginUser) {
        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(ticketStub.getTicketCategory());
        if (verificationCategory == null) {
            throw new JeecgBootException("无效的校验类型");
        }
        switch (verificationCategory) {
            case ONCE:
            case TIMES:
                return Md5Util.md5Encode(ticketStub.getTicketCode() + loginUser.getUsername(),"UTF-8");
            case TERM:
                return generateSecretKey( ticketStub.getTicketCode() + loginUser.getUsername());
        }
        return null;
    }

}
