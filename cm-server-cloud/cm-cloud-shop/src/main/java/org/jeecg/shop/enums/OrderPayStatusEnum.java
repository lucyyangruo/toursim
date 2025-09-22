package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author itcast
 */

@Getter
@AllArgsConstructor
public enum OrderPayStatusEnum {
    NO_PAY("10", "未支付"),
    PAY_SUCCESS("20", "支付成功"),

    LIVE_PAY_STATUS_DZF("0", "待支付"),
    LIVE_PAY_STATUS_YZF("1", "支付成功"),
    LIVE_PAY_STATUS_YGB("2", "已关闭"),
    LIVE_PAY_STATUS_TGCG("3", "退款成功");
    private String status;
    private final String desc;

    public boolean equals(String status) {
        return this.status == status;
    }


}
