package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmShopProduct;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel("购买商品VO")
public class ProductBuyVo extends CmShopProduct {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("购买商品sku")
    private ProductSkuVo productSku;

    @ApiModelProperty("购买数量")
    private Integer totalNum;

    @ApiModelProperty("购买规格")
    private String specSkuId;
    @ApiModelProperty("优惠券抵扣金额")
    private BigDecimal couponMoney;

    @ApiModelProperty("商品总价")
    private BigDecimal totalPrice;

    @ApiModelProperty("商品支付金额")
    private BigDecimal totalPayPrice;

    @ApiModelProperty("商品图片")
    private String productImage;

    @ApiModelProperty("赠送积分")
    private Integer pointsBonus;

    @ApiModelProperty("最大积分抵扣数量")
    private Integer maxPointsNum;

    @ApiModelProperty("积分抵扣数量")
    private Integer pointsNum;

    @ApiModelProperty("积分抵扣金额")
    private BigDecimal pointsMoney;

    @ApiModelProperty("运费")
    private BigDecimal expressPrice;

    @ApiModelProperty("是否参与会员折扣")
    private Boolean isUserGrade;

    @ApiModelProperty("会员等级抵扣的金额")
    private BigDecimal gradeRatio;

    @ApiModelProperty("会员折扣的商品单价")
    private BigDecimal gradeProductPrice;

    @ApiModelProperty("会员折扣的总额差")
    private BigDecimal gradeTotalMoney;

    @ApiModelProperty("供应商金额")
    private BigDecimal supplierMoney;

    @ApiModelProperty("平台金额")
    private BigDecimal sysMoney;
}

