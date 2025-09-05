package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 售后用户发货参数对象
 */
@ApiModel(value = "售后用户发货参数对象")
@Data
public class CmUserDeliveryParam {
    @ApiModelProperty(value = "售后单id",required = true)
    @NotNull(message = "售后单id不能为空")
    private String refundId;
    @ApiModelProperty(value = "物流公司id（顺丰速运:10001，顺丰速运:邮政国内，圆通速递:10003，申通快递:10004，韵达快递:10005，百世快递:10006，中通快递:10007）")
    private String expressId;
    @ApiModelProperty(value = "快递单号")
    private String expressNo;
}
