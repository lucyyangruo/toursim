package org.jeecg.b2b.common.enums;

import lombok.Getter;

/**
 * 发货收货单状态枚举
 */
@Getter
public enum DeliveryStatusEnum {

    WAIT_SHIP(0, "待发货"),
    SHIPPED(1, "已发货"),
    RECEIVED(2, "门店已确认收货"),
    EXCEPTION(3, "异常");

    private final int code;
    private final String label;

    DeliveryStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static String getLabelByCode(int code) {
        for (DeliveryStatusEnum e : values()) {
            if (e.code == code) {
                return e.label;
            }
        }
        return "未知状态";
    }

    public static DeliveryStatusEnum getByCode(int code) {
        for (DeliveryStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }
}
