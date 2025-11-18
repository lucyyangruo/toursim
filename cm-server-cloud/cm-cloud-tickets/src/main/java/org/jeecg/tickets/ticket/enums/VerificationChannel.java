package org.jeecg.tickets.ticket.enums;

/**
 * 核验途径
 */
public enum VerificationChannel {
    MANUAL("人工", "M"),
    MACHINE("闸机", "A");

    public final String value;
    public final String code;

    VerificationChannel(String value, String code) {
        this.value = value;
        this.code = code;
    }
    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
}
