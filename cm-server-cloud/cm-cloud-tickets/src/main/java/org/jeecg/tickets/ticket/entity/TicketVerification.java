package org.jeecg.tickets.ticket.entity;

import lombok.Data;

import java.util.Date;

/**
 * 票种核验明细
 */
@Data
public class TicketVerification {
    Date verificationDate;
    String verificationCode;//二维码认证
    Integer verificationTimes;
    String identityCode; //身份证认证
}
