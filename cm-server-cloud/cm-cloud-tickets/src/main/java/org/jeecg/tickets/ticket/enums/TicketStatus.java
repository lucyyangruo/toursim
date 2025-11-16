package org.jeecg.tickets.ticket.enums;

public enum TicketStatus {
    SALE("售卖中", 1),
    OFF_SALE("下架", 0);
    public final String value;
    public final Integer code;

    TicketStatus(String value, Integer code) {
        this.value = value;
        this.code = code;
    }
}
