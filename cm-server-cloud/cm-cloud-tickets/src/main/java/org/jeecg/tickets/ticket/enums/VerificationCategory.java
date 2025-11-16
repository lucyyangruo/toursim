package org.jeecg.tickets.ticket.enums;

/**
 * 核验类型
 */
public enum VerificationCategory {
    ONCE("单次卡", "once"),
    TIMES("次卡", "times"),
    TERM("长期卡", "term");

    public final String value;
    public final String code;

    VerificationCategory(String value, String code) {
        this.value = value;
        this.code = code;
    }

    public static VerificationCategory getVerificationCategoryByCode(String code) {
        for (VerificationCategory verificationCategory : VerificationCategory.values()) {
            if (verificationCategory.code.equals(code)) {
                return verificationCategory;
            }
        }

        return null;
    }
    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
}
