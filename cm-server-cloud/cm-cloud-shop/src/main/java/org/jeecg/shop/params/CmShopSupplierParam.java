package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 商户基本信息参数对象
 */
@Data
@ApiModel(value="商户基本信息参数对象", description="商户基本信息参数对象")
public class CmShopSupplierParam{
    @ApiModelProperty(value = "商户名称")
    private String name;
    @ApiModelProperty(value = "真实姓名")
    private String realName;
    @ApiModelProperty(value = "联系电话")
    private String linkPhone;
    @ApiModelProperty(value = "联系地址")
    private String address;
    @ApiModelProperty(value = "主营类别")
    private String categoryId;
    @ApiModelProperty(value = "营业执照")
    private String businessId;
    @ApiModelProperty(value = "许可证")
    private String permit;
    @ApiModelProperty(value = "身份证正面")
    private String certFront;
    @ApiModelProperty(value = "身份证背面")
    private String certBack;
    @ApiModelProperty(value = "门牌照")
    private String doorLicensePlate;
    @ApiModelProperty(value = "经营类目（美食:CY、助老超市SP、生活服务:SHFW）")
    private String supplierType;
    @ApiModelProperty(value = "商家介绍")
    private String description;
    @ApiModelProperty(value = "logo")
    private String logoId;
}
