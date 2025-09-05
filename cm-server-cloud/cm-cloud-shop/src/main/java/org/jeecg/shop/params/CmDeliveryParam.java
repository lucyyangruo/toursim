package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 发货参数
 */
@Data
@ApiModel(value = "发货参数对象")
public class CmDeliveryParam {
    @ApiModelProperty(value = "订单id",required = true)
    @NotBlank(message = "订单id不能为空")
    private String orderId;
    @ApiModelProperty(value = "物流公司id（顺丰速运:10001，顺丰速运:邮政国内，圆通速递:10003，申通快递:10004，韵达快递:10005，百世快递:10006，中通快递:10007）",required = true)
    @NotBlank(message = "物流公司不能为空")
    private String expressId;
    @ApiModelProperty(value = "物流单号",required = true)
    @NotBlank(message = "物流单号不能为空")
    private String expressNo;
    @ApiModelProperty(value="订单标识")
    private String orderFlag;
}
