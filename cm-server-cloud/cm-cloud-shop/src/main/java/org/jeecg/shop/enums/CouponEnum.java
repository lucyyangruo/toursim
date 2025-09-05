package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author itcast
 */

@Getter
@AllArgsConstructor
public enum CouponEnum {
    FULL_REDUCTION("10", "满减券"),
    DIS_COUNT("20", "折扣券");

    private String code;
    private String text;
}
