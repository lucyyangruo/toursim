package org.jeecg.tickets.ticket.view;

import lombok.Data;

import java.util.Date;

@Data
public class TicketRefundInfoView {
    String orderCode;
    String refundReason;
    Integer refundAmount;
    Date refundTime;
    String refundStatus;
    String refundAnswer;

    String userId;
    String ticketCode;
    String ticketName;
    Date verificationDate;

}
