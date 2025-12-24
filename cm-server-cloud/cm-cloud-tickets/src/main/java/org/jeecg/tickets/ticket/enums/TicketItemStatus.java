package org.jeecg.tickets.ticket.enums;

public enum TicketItemStatus {
    EFFECTIVE("effective"),
    DEPRECATED("deprecated"),
    INEFFECTIVE("ineffective");
    public final String code;

    TicketItemStatus(String code) {
        this.code = code;
    }
}
