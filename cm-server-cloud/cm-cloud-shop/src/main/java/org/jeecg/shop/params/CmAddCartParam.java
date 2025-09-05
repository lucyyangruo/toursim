package org.jeecg.shop.params;

import lombok.Data;

@Data
public class CmAddCartParam {
    private String productId;
    private Integer totalNum;
}
