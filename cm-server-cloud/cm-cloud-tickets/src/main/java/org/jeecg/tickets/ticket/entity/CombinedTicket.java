package org.jeecg.tickets.ticket.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 联票
 */
@Data
public class CombinedTicket {
    String ticketCode;
    String ticketName;
    String ticketSummary;
    BigDecimal ticketPrice;

}
