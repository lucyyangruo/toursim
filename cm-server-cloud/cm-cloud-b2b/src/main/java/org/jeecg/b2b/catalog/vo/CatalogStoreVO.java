package org.jeecg.b2b.catalog.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalogTier;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "目录商品门店侧视图", description = "门店可见字段，不含 preferredQuoteId 等敏感信息")
public class CatalogStoreVO {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "平台展示商品名称")
    private String productName;

    @ApiModelProperty(value = "平台展示图片 JSON 数组")
    private String productImages;

    @ApiModelProperty(value = "分类 ID")
    private String categoryId;

    @ApiModelProperty(value = "计量单位")
    private String unit;

    @ApiModelProperty(value = "平台基础刊价")
    private BigDecimal basePrice;

    @ApiModelProperty(value = "门店最低起订量")
    private Integer minOrderQty;

    @ApiModelProperty(value = "服务费率")
    private BigDecimal commissionRate;

    @ApiModelProperty(value = "状态 1=上架 0=下架 2=售罄")
    private Integer status;

    @ApiModelProperty(value = "排序权重")
    private Integer sortOrder;

    @ApiModelProperty(value = "商品详情")
    private String description;

    @ApiModelProperty(value = "门店侧阶梯价列表")
    private List<CmB2bPlatformCatalogTier> catalogTiers;
}
