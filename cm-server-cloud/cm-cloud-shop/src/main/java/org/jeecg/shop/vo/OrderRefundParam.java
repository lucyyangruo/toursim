package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import java.io.Serializable;


@Data
@Accessors(chain = true)
@ApiModel(value = "OrderRefundParam", description = "售后单参数对象")
public class OrderRefundParam implements Serializable {
    @ApiModelProperty("订单商品Id")
    private String orderProductId;
    @ApiModelProperty("用户售后申请说明")
    private String content;
    @ApiModelProperty("用户售后种类(10退货退款 20换货 30仅退款)")
    private String type;
}
