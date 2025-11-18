package org.jeecg.tickets.scenic.enums;

public enum ScenicLevel {
    AAAAA("AAAAA级景区", "5A"),
    AAAA("AAAA级景区", "4A"),
    AAA("AAA级景区", "3A"),
    AA("AA级景区", "2A"),
    A("A级景区", "1A"),
    Z("普通景区", "0A");
    public final String value;
    public final String code;

    ScenicLevel(String value, String code) {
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

