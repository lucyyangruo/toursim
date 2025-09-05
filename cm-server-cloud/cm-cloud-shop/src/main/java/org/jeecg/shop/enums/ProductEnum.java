package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 拼团商品类型
 *
 */
@Getter
@AllArgsConstructor
public enum ProductEnum {

    PRODUCT("1", "商品类型"),
    TOURISM_PRODUCT("2", "旅游商品类型");

    private final String type;
    private final String name;

}
