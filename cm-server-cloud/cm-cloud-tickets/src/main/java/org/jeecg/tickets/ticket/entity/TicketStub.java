package org.jeecg.tickets.ticket.entity;

import lombok.Data;

/**
 * 实际票根
 * 通过这个进行统一票务管理
 */
@Data
public class TicketStub{
    String ticketCode;
    String ticketCategory;
    String ticketType;
    String verificationCategory;
    String verificationChannel;
    Integer verificationTimes = 1;
}
