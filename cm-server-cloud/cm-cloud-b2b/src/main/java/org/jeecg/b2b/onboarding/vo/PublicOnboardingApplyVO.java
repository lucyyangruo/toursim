package org.jeecg.b2b.onboarding.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "B2B公开入驻申请", description = "二维码或公开链接提交的B2B入驻资料")
public class PublicOnboardingApplyVO {

    @ApiModelProperty(value = "主体类型 SUPPLIER/STORE", required = true)
    private String merchantType;

    @ApiModelProperty(value = "认证类型 PERSONAL/MERCHANT/SUPPLIER", required = true)
    private String authType;

    @ApiModelProperty(value = "供应商名称或门店名称", required = true)
    private String name;

    @ApiModelProperty(value = "logo文件ID或URL")
    private String logoId;

    @ApiModelProperty(value = "营业执照图片")
    private String businessLicense;

    @ApiModelProperty(value = "主营类别", required = true)
    private String mainCategory;

    @ApiModelProperty(value = "店铺类别 1=普通 2=自营 3=文旅优选")
    private Integer storeType;

    @ApiModelProperty(value = "联系人", required = true)
    private String contactPerson;

    @ApiModelProperty(value = "联系电话", required = true)
    private String contactPhone;

    @ApiModelProperty(value = "联系地址", required = true)
    private String address;

    @ApiModelProperty(value = "银行账号")
    private String bankAccount;

    @ApiModelProperty(value = "开户行")
    private String bankName;

    @ApiModelProperty(value = "开户行号")
    private String bankNo;

    @ApiModelProperty(value = "简介")
    private String description;

    @ApiModelProperty(value = "店铺照片，多张")
    private String storePhotos;

    @ApiModelProperty(value = "地图地址")
    private String mapAddress;

    @ApiModelProperty(value = "地图坐标")
    private String coordinate;
}
