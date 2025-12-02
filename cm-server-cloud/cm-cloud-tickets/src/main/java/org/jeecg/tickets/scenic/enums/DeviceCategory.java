package org.jeecg.tickets.scenic.enums;

public enum DeviceCategory {
    DOOR("门禁","door");
    public final String value;
    public final String code;

    DeviceCategory(String value, String code) {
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
