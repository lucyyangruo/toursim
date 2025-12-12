package org.jeecg.tickets.ticket.enums;

public enum OrderStatus {
    PAY("已付款", 1),
    APPLY_REFUND("退款中", 3),
    REFUND_REJECTED("拒绝退款", 4),
    REFUND("已退款", -1),
    UNPAY("未付款", 0);
    public final String value;
    public final Integer code;

    OrderStatus(String value, Integer code) {
        this.value = value;
        this.code = code;
    }
}
