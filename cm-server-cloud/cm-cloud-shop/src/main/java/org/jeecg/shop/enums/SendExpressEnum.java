package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物流公司枚举
 */
@Getter
@AllArgsConstructor
public enum SendExpressEnum {

    SHUNFENG("10001", "顺丰速运","shunfeng"),
    YZ_GUONEI("10002", "邮政国内","yzguonei"),
    YUANTONG("10003", "圆通速递","yuantong"),
    SHENTONG("10004", "申通快递","shentong"),
    YUNDA("10005", "韵达快递","yunda"),
    BAISHI("10006", "百世快递","huitongkuaidi"),
    ZHONGTONG("10007", "中通快递","zhongtong"),
    QITA("0", "其他","qita");

    private final String expressId;
    private final String expressName;
    private final String expressCode;

    /**
     * 根据expressId获得对应枚举
     */
    public static SendExpressEnum getSendExpressInfo(String expressId) {
        for (SendExpressEnum orderStatusEnum : values()) {
            if (orderStatusEnum.expressId.equals(expressId)) {
                return orderStatusEnum;
            }
        }
        return null;
    }
}


