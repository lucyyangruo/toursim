package org.jeecg.tickets.museum.enums;

/**
 * 景区状态
 */
public enum CommandStatus {
    UNEXECUTED("未执行", "NO"),
    EXECUTED("已执行", "YES");

    public final String value;
    public final String code;

    CommandStatus(String value, String code) {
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
