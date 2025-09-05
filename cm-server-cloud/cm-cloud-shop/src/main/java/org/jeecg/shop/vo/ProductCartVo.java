package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel("购物车商品详情VO")
public class ProductCartVo{

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("购物车id")
    private String cartId;

    @ApiModelProperty("商品图片")
    private String productImage;

    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("产品价格")
    private BigDecimal productPrice;

    @ApiModelProperty("规格属性")
    private String productAttr;

    @ApiModelProperty("库存")
    private Integer stockNum;

    @ApiModelProperty("规格id")
    private String specSkuId;

    @ApiModelProperty("规格类型")
    private String specType;

    @ApiModelProperty("是否删除")
    private Integer delFlag;

    @ApiModelProperty("产品状态(10上架 20仓库中 30回收站)")
    private String productStatus;

    @ApiModelProperty("是否会员折扣价")
    private Boolean isUserGrade;

    @ApiModelProperty("是否允许等级折扣")
    private String isEnableGrade;

    @ApiModelProperty("单独设置折扣的配置")
    private String aloneGradeEquity;

    @ApiModelProperty("会员折扣设置(0默认等级折扣 1单独设置折扣)")
    private String isAloneGrade;

    @ApiModelProperty("折扣金额类型(10百分比 20固定金额)")
    private Integer aloneGradeType;

    @ApiModelProperty(value = "商品数量")
    private java.lang.Integer totalNum;

    @ApiModelProperty(value = "加入时价格")
    private java.math.BigDecimal joinPrice;

    @ApiModelProperty(value = "商品id")
    private String productId;
}
