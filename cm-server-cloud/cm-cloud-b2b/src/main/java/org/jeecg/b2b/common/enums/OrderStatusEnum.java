package org.jeecg.b2b.common.enums;

import lombok.Getter;

/**
 * 门店采购单状态枚举
 */
@Getter
public enum OrderStatusEnum {

    WAIT_PAY(0, "待支付"),
    PAID_WAIT_COLLECTIVE(1, "已支付，待集采"),
    COLLECTING(2, "集采中"),
    DELIVERING(3, "发货中"),
    PARTIAL_RECEIVED(4, "部分收货"),
    COMPLETED(5, "已完成"),
    CANCELLED(6, "已取消"),
    REFUNDING(7, "退款中"),
    REFUNDED(8, "已退款");

    private final int code;
    private final String label;

    OrderStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static String getLabelByCode(int code) {
        for (OrderStatusEnum e : values()) {
            if (e.code == code) {
                return e.label;
            }
        }
        return "未知状态";
    }

    public static OrderStatusEnum getByCode(int code) {
        for (OrderStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }
}
