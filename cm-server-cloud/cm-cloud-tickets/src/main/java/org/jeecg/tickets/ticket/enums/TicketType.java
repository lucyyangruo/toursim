package org.jeecg.tickets.ticket.enums;

/**
 * 票种
 */
public enum TicketType {
    QR("二维码", "Q"),
    ID_CARD("身份证", "I"),
    FACE("人脸", "F");

    public final String value;
    public final String code;

    TicketType(String value, String code) {
        this.value = value;
        this.code = code;
    }
    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
    public static TicketType getTicketTypeByCode(String code) {
        for (TicketType ticketType : TicketType.values()) {
            if (ticketType.code.equals(code)) {
                return ticketType;
            }
        }
        return null;
    }
}
