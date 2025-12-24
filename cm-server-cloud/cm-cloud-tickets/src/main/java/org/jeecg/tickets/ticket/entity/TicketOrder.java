package org.jeecg.tickets.ticket.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 实际票据订单
 * 通过这个进行支付
 */
@Data
public class TicketOrder {
    String orderCode;
    String userId;
    String ticketCode;
    String ticketName;
    Date verificationDate;
    Date purchaseTime;
    Integer price;
    Integer orderStatus;
    String scenicId;
    String ticketCategory;
    String identityCode;
    String traceCode;
}
