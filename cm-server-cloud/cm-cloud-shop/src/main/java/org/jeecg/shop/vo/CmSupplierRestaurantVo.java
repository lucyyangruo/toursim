package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.shop.entity.CategoryTree;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.entity.CmShopProductComment;

import java.util.List;

@Data
@ApiModel(value = "供应商数据VO")
public class CmSupplierRestaurantVo {
    @ApiModelProperty("类型")
    private List<CategoryTree> typeList;
    @ApiModelProperty("商品")
    private List<CmShopProduct> productList;
    @ApiModelProperty("评价")
    private List<CmShopProductComment> commentList;
}
