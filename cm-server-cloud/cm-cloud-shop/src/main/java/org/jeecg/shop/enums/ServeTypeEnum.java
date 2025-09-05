
package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ServeTypeEnum {
    ZJFW("助洁服务", "zjfw"),
    ZYFW("助医服务", "zyfw"),
    ZXFW("助行服务", "zxfw"),
    ZHFW("照护服务", "zhfw");
    private String name;
    private String value;
    public static String getName(String value) {
        ServeTypeEnum[] enums = values();
        for (ServeTypeEnum item : enums) {
            if (item.getValue().equals(value)) {
                return item.getName();
            }
        }
        return null;
    }
}