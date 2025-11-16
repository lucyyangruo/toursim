package org.jeecg.tickets.ticket.enums;

public enum TicketItemStatus {
    EFFECTIVE("effective"),
    INEFFECTIVE("ineffective");
    public final String code;

    TicketItemStatus(String code) {
        this.code = code;
    }
}
