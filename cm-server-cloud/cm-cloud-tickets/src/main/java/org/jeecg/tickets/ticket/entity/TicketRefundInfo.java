package org.jeecg.tickets.ticket.entity;

import lombok.Data;

import java.util.Date;

/**
 * 退款信息
 */
@Data
public class TicketRefundInfo {
    String orderCode;
    String refundReason;
    Integer refundAmount;
    Date refundTime;
    String refundStatus;
    String refundAnswer;
}
