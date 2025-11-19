package org.jeecg.tickets.scenic.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 景区票
 */
@Data
public class ScenicTicket {
    String scenicId;
    String scenicName;
    String ticketCode;
    String ticketName;
    String ticketSummary;
    BigDecimal ticketPrice;
    Integer status;
}
