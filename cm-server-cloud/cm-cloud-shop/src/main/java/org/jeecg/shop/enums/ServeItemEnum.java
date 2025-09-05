package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import static org.apache.logging.log4j.Level.values;

@Getter
@AllArgsConstructor
public enum ServeItemEnum {

    SCHFW("市场化服务", "0");

    private String name;
    private String value;

    public static String getName(String value) {
        ServeItemEnum[] enums = values();
        for (ServeItemEnum item : enums) {
            if (item.getValue().equals(value)) {
                return item.getName();
            }
        }
        return null;
    }
}
