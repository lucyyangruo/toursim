package org.jeecg.tickets.scenic.enums;

public enum DeviceBrand {
    CHM("城隍庙", "chm"),
    DH("大华", "dh");
    public final String value;
    public final String code;

    DeviceBrand(String value, String code) {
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
