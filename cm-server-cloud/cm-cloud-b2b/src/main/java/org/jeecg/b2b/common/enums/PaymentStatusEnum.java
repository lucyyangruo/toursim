package org.jeecg.b2b.common.enums;

import lombok.Getter;

/**
 * 支付状态枚举
 */
@Getter
public enum PaymentStatusEnum {

    WAIT_PAY(0, "待支付"),
    SUCCESS(1, "支付成功"),
    FAILED(2, "支付失败"),
    REFUNDED(3, "已退款");

    private final int code;
    private final String label;

    PaymentStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static String getLabelByCode(int code) {
        for (PaymentStatusEnum e : values()) {
            if (e.code == code) {
                return e.label;
            }
        }
        return "未知状态";
    }

    public static PaymentStatusEnum getByCode(int code) {
        for (PaymentStatusEnum e : values()) {
            if (e.code == code) {
                return e;
            }
        }
        return null;
    }
}
