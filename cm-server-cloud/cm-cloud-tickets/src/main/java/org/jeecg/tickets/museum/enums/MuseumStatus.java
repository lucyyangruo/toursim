package org.jeecg.tickets.museum.enums;

/**
 * 景区状态
 */
public enum MuseumStatus {
    OPENING("正常开放", "O"),
    CLOSING("暂不提供服务", "N"),
    UNEXECUTED("未执行", "NO"),
    EXECUTED("已执行", "YES");

    public final String value;
    public final String code;

    MuseumStatus(String value, String code) {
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
