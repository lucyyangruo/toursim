package org.jeecg.b2b.store.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "门店入驻申请VO")
public class StoreApplyVO {

    @ApiModelProperty(value = "门店名称", required = true)
    private String storeName;

    @ApiModelProperty(value = "门店类型 1=普通门店 2=连锁门店")
    private Integer storeType;

    @ApiModelProperty(value = "负责人姓名", required = true)
    private String contactPerson;

    @ApiModelProperty(value = "联系电话", required = true)
    private String contactPhone;

    @ApiModelProperty(value = "联系邮箱")
    private String contactEmail;

    @ApiModelProperty(value = "省份")
    private String province;

    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "详细地址", required = true)
    private String address;

    @ApiModelProperty(value = "营业执照图片URL")
    private String businessLicense;
}
