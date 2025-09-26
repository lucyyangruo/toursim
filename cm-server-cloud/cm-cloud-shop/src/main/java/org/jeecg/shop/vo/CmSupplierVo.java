package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.shop.entity.CmShopProduct;

import java.util.List;

@Data
@ApiModel(value = "供应商数据VO")
public class CmSupplierVo {
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("供应商名称")
    private String name;
    @ApiModelProperty("门牌照")
    private String logoId;
    @ApiModelProperty("营业时间")
    private String businessTime;
    @ApiModelProperty("实际销量")
    private String productSales;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("坐标")
    private String coordinate;
    @ApiModelProperty("距离单位（km）")
    private Double distance;
    @ApiModelProperty("创建时间")
    private String createTime;
    @ApiModelProperty(value = "联系电话")
    private String linkPhone;
    @ApiModelProperty(value = "地址")
    private String address;
    @ApiModelProperty(value = "商家介绍")
    private String description;
    @ApiModelProperty(value = "店铺类别")
    @Dict(dicCode = "store_type")
    private String storeType;
    private String storeType_dictText;
    @ApiModelProperty("产品信息")
    List<CmShopProduct> productList;
}
