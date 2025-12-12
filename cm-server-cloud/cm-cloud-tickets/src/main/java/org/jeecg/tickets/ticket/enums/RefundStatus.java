package org.jeecg.tickets.ticket.enums;

public enum RefundStatus {
    REFUNDING("处理中", "refunding"),
    DONE("已退款", "done"),
    REJECTED("拒绝", "rejected");
    public final String value;
    public final String code;

    RefundStatus(String value, String code) {
        this.value = value;
        this.code = code;
    }
}
