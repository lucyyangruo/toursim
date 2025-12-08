package org.jeecg.tickets.ticket.entity;

import lombok.Data;

/**
 * 退款信息
 */
@Data
public class TicketRefundInfo {
    String orderCode;
    String refundReason;
    String refundAmount;
    String refundDate;
    String refundStatus;
}
