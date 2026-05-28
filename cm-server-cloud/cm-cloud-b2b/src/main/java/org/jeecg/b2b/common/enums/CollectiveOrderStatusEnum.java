package org.jeecg.b2b.common.enums;

import lombok.Getter;

/**
 * 集采汇总单状态枚举
 */
@Getter
public enum CollectiveOrderStatusEnum {

    WAIT_SUPPLIER_CONFIRM(0, "待供应商确认"),
    SUPPLIER_CONFIRMED(1, "供应商已确认"),
    DELIVERING(2, "发货中"),
    PARTIAL_DELIVERED(3, "部分发货"),
    ALL_DELIVERED(4, "全部发货完成"),
    COMPLETED(5, "已完成"),
    CANCELLED(6, "已取消");

    private final int code;
    private final String label;

    CollectiveOrderStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static String getLabelByCode(int code) {
        for (CollectiveOrderStatusEnum e : values()) {
            if (e.code == code) {
                return e.label;
            }
        }
        return "未知状态";
    }

    public static CollectiveOrderStatusEnum getByCode(int code) {
        for (CollectiveOrderStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }
}
