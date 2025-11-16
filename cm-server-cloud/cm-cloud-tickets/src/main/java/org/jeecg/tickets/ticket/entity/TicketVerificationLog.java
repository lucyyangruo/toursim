package org.jeecg.tickets.ticket.entity;

import java.util.Date;

/**
 * 票种核销记录
 */
public class TicketVerificationLog {
    String itemId;
    Date verificationTime;
    String verificationCode;
    String verificationChannel;
}
