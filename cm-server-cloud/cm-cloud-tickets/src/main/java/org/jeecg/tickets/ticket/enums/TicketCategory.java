package org.jeecg.tickets.ticket.enums;

/**
 * 分类
 */
public enum TicketCategory {
    SCENIC("景区门票", "scenic"),
    SERVICE("旅游服务", "service"),
    TRAFFIC("设施交通", "traffic"),
    UNION("联票套票", "union");

    public final String value;
    public final String code;

    TicketCategory(String value, String code) {
        this.value = value;
        this.code = code;
    }
    public static TicketCategory getTicketCategory(String code) {
        if ( code == null ) {
            throw new IllegalArgumentException("code is null");
        }
        for (TicketCategory ticketCategory : TicketCategory.values()) {
            if (ticketCategory.code.equals(code)) {
                return ticketCategory;
            }
        }

        return null;
    }
    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
}
