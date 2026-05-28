package org.jeecg.b2b.catalog.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "目录商品新增/编辑 VO")
public class CatalogAddVO {

    @ApiModelProperty(value = "主键（编辑时必填）")
    private String id;

    @ApiModelProperty(value = "平台展示商品名称", required = true)
    private String productName;

    @ApiModelProperty(value = "平台展示图片 JSON 数组")
    private String productImages;

    @ApiModelProperty(value = "分类 ID")
    private String categoryId;

    @ApiModelProperty(value = "计量单位", required = true)
    private String unit;

    @ApiModelProperty(value = "平台基础刊价（无阶梯时生效）", required = true)
    private BigDecimal basePrice;

    @ApiModelProperty(value = "门店最低起订量")
    private Integer minOrderQty;

    @ApiModelProperty(value = "服务费率（默认0）")
    private BigDecimal commissionRate;

    @ApiModelProperty(value = "当前优选供应商报价 ID")
    private String preferredQuoteId;

    @ApiModelProperty(value = "排序权重")
    private Integer sortOrder;

    @ApiModelProperty(value = "商品详情（富文本）")
    private String description;

    @ApiModelProperty(value = "门店侧阶梯价列表（可为空）")
    private List<TierVO> catalogTiers;

    @Data
    public static class TierVO {
        @ApiModelProperty(value = "阶梯最低数量（含）")
        private Integer minQty;
        @ApiModelProperty(value = "阶梯最高数量（null 表示无上限）")
        private Integer maxQty;
        @ApiModelProperty(value = "该阶梯对门店的单价")
        private BigDecimal unitPrice;
    }
}
