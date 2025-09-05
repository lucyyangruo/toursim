package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 商品信息参数对象
 */
@Data
@ApiModel(value="商品信息参数对象", description="商品信息参数对象")
public class CmShopProductParam {
    private String id;
    @ApiModelProperty(value = "商品名称",required = true)
    @NotBlank(message = "商品名称不能为空")
    private String productName;
    @ApiModelProperty(value = "商品编码")
    private String productNo;
    @ApiModelProperty(value = "所属分类",required = true)
    @NotBlank(message = "所属分类不能为空")
    private String categoryId;
    @ApiModelProperty(value = "销售状态(10销售中 20仓库中 30回收站)",required = true)
    @NotBlank(message = "销售状态不能为空")
    private String productStatus;
    @ApiModelProperty(value = "商品视频")
    private String videoId;
    @ApiModelProperty(value = "视频封面")
    private String posterId;
    @ApiModelProperty(value = "商品卖点")
    private String sellingPoint;
    @ApiModelProperty(value = "库存计算方式(10下单减库存 20付款减库存)",required = true)
    @NotBlank(message = "库存计算方式不能为空")
    private String deductStockType;
    @ApiModelProperty(value = "产品规格(10单规格 20多规格)")
    private String specType;
    @ApiModelProperty(value = "详情内容")
    private String content;
    @ApiModelProperty(value = "是否开启积分赠送(1是 0否)")
    private String isPointsGift;
    @ApiModelProperty(value = "是否允许使用积分抵扣(1是 0否)")
    private String isPointsDiscount;
    @ApiModelProperty(value = "最大积分抵扣数量")
    @Min(value = 0, message = "限购数量不能小于0")
    private Integer maxPointsDiscount;
    @ApiModelProperty(value = "是否开启会员折扣(1开启 0关闭)")
    private String isEnableGrade;
    @ApiModelProperty(value = "会员折扣设置(0默认等级折扣 1单独设置折扣)")
    private String isAloneGrade;
    @ApiModelProperty(value = "是否热门(1是 0否)")
    private String productHot;
    @ApiModelProperty(value = "特价商品设置(1是 0否)")
    private String productSpecialOffer;
    @ApiModelProperty(value="商品属性(1实物商品 0虚拟商品（无须发货）)")
    private String isVirtual;
    @ApiModelProperty(value = "初始销量")
    @Min(value = 0, message = "限购数量不能小于0")
    private Integer salesInitial;
    @ApiModelProperty(value = "商品排序",required = true)
    @NotNull(message = "商品排序不能为空")
    @Min(value = 0, message = "限购数量不能小于0")
    private Integer productSort;
    @ApiModelProperty(value = "限购数量(0为不限)",required = true)
    @NotNull(message = "限购数量不能为空")
    @Min(value = 0, message = "限购数量不能小于0")
    private Integer limitNum;
    @ApiModelProperty(value = "发货类型(1自动 0手动)")
    private String virtualAuto;
    @ApiModelProperty(value = "虚拟内容")
    private String virtualContent;
    @ApiModelProperty(value = "会员等级限制")
    private String gradeIds;

    //规格库存(sku)
    @ApiModelProperty(value = "产品价格",required = true)
    @NotNull(message = "产品价格不能为空")
    private BigDecimal productPrice;
    @ApiModelProperty(value = "产品划线价",required = true)
    @NotNull(message = "产品划线价不能为空")
    private BigDecimal linePrice;
    @ApiModelProperty(value = "库存数量",required = true)
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "限购数量不能小于0")
    private Integer stockNum;
    @ApiModelProperty(value = "商品重量(Kg)",required = true)
    @NotNull(message = "商品重量(Kg)不能为空")
    private Double productWeight;

    //商品图片(image)
    @ApiModelProperty(value = "商品图片",required = true)
    @NotBlank(message = "商品图片不能为空")
    private String imageId;
    @ApiModelProperty(value = "详情类型(0图文 1纯图)")
    private String imageType;

    public CmShopProductParam() {
        this.imageType = "0";
        this.productSpecialOffer = "0";
        this.productHot = "0";
        this.isVirtual = "1";
        this.isAloneGrade = "0";
        this.isEnableGrade = "0";
        this.isPointsDiscount = "0";
        this.isPointsGift = "0";
        this.specType = "10";
        this.productStatus = "20";
        this.deductStockType = "20";
    }
}
