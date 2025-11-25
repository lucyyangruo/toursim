package org.jeecg.tickets.ticket.view;

import lombok.Data;
import org.jeecg.tickets.ticket.entity.UnionTicketInfo;
import org.jeecg.tickets.ticket.enums.TicketCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
@Data
public class CombinedTicketView {
    String ticketCode;
    String ticketName;
    String ticketSummary;
    final String ticketCategory = TicketCategory.UNION.code;
    BigDecimal ticketPrice;
    Integer ticketStatus;
    List<UnionTicketInfo> subTickets = new ArrayList<>();
}
