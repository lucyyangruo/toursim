package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 订单地址参数
 */
@Data
@ApiModel(value = "订单地址参数对象")
public class CmShopOrderAddressParam {
    @NotBlank(message = "地址id不能为空")
    @ApiModelProperty(value = "地址id",required = true)
    private String id;
    @NotBlank(message = "订单id不能为空")
    @ApiModelProperty(value = "订单id",required = true)
    private String orderId;
    @NotBlank(message = "姓名不能为空")
    @ApiModelProperty(value = "收货人姓名",required = true)
    private String name;
    @NotBlank(message = "联系电话不能为空")
    @ApiModelProperty(value = "联系电话",required = true)
    private String phone;
    @NotBlank(message = "省份id不能为空")
    @ApiModelProperty(value = "所在省份id",required = true)
    private String provinceId;
    @NotBlank(message = "城市id不能为空")
    @ApiModelProperty(value = "所在城市id",required = true)
    private String cityId;
    @NotBlank(message = "区id不能为空")
    @ApiModelProperty(value = "所在区id",required = true)
    private String regionId;
    @NotBlank(message = "详细地址不能为空")
    @ApiModelProperty(value = "详细地址",required = true)
    private String detail;
}
