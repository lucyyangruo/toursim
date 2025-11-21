package org.jeecg.tickets.ticket.entity;

import lombok.Data;

import java.util.Date;

/**
 * 实际到手票据
 * 通过这个进行交易和核验
 */
@Data
public class TicketItem {
    /**
     * 票据号-直接引用票务订单号
     */
    String itemId;
    /**
     * 票据号-直接引用票务订单号
     */
    String userId;
    String ticketName;
    String ticketCategory;

    String ticketCode;
    Date verificationDate;
    String verificationCategory;
    String verificationCode;
    String ticketStatus;
    String identityCode;

}
