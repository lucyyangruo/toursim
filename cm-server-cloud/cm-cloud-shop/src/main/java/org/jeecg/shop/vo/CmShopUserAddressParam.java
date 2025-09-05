package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@ApiModel(value = "我的地址参数对象", description = "我的地址参数对象")
public class CmShopUserAddressParam {
    @ApiModelProperty("id")
    private String id;
    @ApiModelProperty("收货人姓名")
    private String name;
    @ApiModelProperty("联系电话")
    private String phone;
    @ApiModelProperty("所在省份id")
    private String provinceId;
    @ApiModelProperty("所在城市id")
    private String cityId;
    @ApiModelProperty("所在区id")
    private String regionId;
    @ApiModelProperty("详细地址")
    private String detail;
    @ApiModelProperty("是否为默认地址")
    private Boolean isAddress = false;
    @ApiModelProperty(value = "标签（0：家 1：公司 2：学校 3：其他）")
    private String label;
}
