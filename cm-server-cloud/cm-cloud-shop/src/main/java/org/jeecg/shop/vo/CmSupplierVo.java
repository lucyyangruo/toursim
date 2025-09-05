package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;

import java.util.List;

@Data
@ApiModel(value = "供应商数据VO")
public class CmSupplierVo {
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("供应商名称")
    private String name;
    @ApiModelProperty("门牌照")
    private String doorLicensePlate;
    @ApiModelProperty("营业时间")
    private String businessTime;
    @ApiModelProperty("实际销量")
    private String productSales;
    @ApiModelProperty("分类")
    private String serviceType;
    private String serviceType_dictText;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("供应商id")
    private String supplierId;
    @ApiModelProperty("供应商类型")
    private String supplierType;
    @ApiModelProperty("坐标")
    private String coordinate;
    @ApiModelProperty("距离")
    private Double distance;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty("服务项目")
    List<CmServeItem> serveItemList;
    @ApiModelProperty("门店店员")
    List<CmStoreClerk> storeClerkList;
    @ApiModelProperty(value = "联系电话")
    private String linkPhone;
    @ApiModelProperty(value = "服务标准")
    private String serviceStandard;
    @ApiModelProperty(value = "服务售后详情")
    private String serviceRefundDetails;
    @ApiModelProperty(value = "地址")
    private String address;
    @ApiModelProperty(value = "商家介绍")
    private String description;
    @ApiModelProperty(value = "餐饮数据")
    private CmSupplierRestaurantVo restaurantData;
}
