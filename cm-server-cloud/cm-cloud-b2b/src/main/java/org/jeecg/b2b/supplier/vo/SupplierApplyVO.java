package org.jeecg.b2b.supplier.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
@ApiModel(value = "供应商入驻申请VO")
public class SupplierApplyVO {

    @NotBlank(message = "供应商名称不能为空")
    @ApiModelProperty(value = "供应商名称（公司名）", required = true)
    private String supplierName;

    @NotBlank(message = "认证类型不能为空")
    @ApiModelProperty(value = "认证类型 PERSONAL/MERCHANT/SUPPLIER", required = true)
    private String authType;

    @ApiModelProperty(value = "logo文件ID或URL")
    private String logoId;

    @ApiModelProperty(value = "供应商店铺类别 1=普通 2=自营 3=文旅优选")
    private Integer storeType;

    @ApiModelProperty(value = "主营类别")
    private String mainCategory;

    @NotBlank(message = "联系人不能为空")
    @ApiModelProperty(value = "联系人姓名", required = true)
    private String contactPerson;

    @NotBlank(message = "联系电话不能为空")
    @ApiModelProperty(value = "联系电话", required = true)
    private String contactPhone;

    @ApiModelProperty(value = "联系邮箱")
    private String contactEmail;

    @ApiModelProperty(value = "省份")
    private String province;

    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "详细地址")
    @NotBlank(message = "联系地址不能为空")
    private String address;

    @ApiModelProperty(value = "营业执照图片URL")
    private String businessLicense;

    @ApiModelProperty(value = "经营品类（多个，逗号分隔）")
    private String categoryIds;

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

    @ApiModelProperty(value = "关联已有供应商 ID（可选）")
    private String supplySourceId;

    @ApiModelProperty(value = "信用额度（预留）")
    private BigDecimal creditLimit;
}
