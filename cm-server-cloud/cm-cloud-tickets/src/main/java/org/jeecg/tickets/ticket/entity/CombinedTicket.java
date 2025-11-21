package org.jeecg.tickets.ticket.entity;

import lombok.Data;
import org.jeecg.tickets.ticket.enums.TicketCategory;

import java.math.BigDecimal;

/**
 * 联票
 */
@Data
public class CombinedTicket {
    String ticketCode;
    String ticketName;
    String ticketSummary;
    final String ticketCategory = TicketCategory.UNION.code;
    BigDecimal ticketPrice;
    Integer ticketStatus;

}
