package org.jeecg.shop.vo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;


/**
 * 订单参数
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "订单参数对象", description = "订单参数对象")
public class OrderBuyParam implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("发货方式")
    private String delivery;
    @ApiModelProperty("上门自提门店id")
    private String storeId;
    @ApiModelProperty("是否使用积分")
    private Boolean isUsePoints;
    @ApiModelProperty("使用优惠券id")
    private String couponId;
    @ApiModelProperty("支付渠道来源(mp,wx,h5)")
    private String paySource;
    @ApiModelProperty("商品id")
    private String productId;
    @ApiModelProperty("购买商品数量")
    private Integer productNum;
    @ApiModelProperty("商品specId")
    private String specSkuId;
    @ApiModelProperty("商品skuId")
    private String productSkuId;
    @ApiModelProperty("自提电话")
    private String phone;
    @ApiModelProperty("自提联系人")
    private String linkman;
    @ApiModelProperty("订单备注")
    private String remark;
    @ApiModelProperty("购物车")
    private String cartIds;
    @ApiModelProperty("小程序用户id")
    private String userID;
    @ApiModelProperty("门店参数")
    private Map<Integer, StoreData> supplier;
    @ApiModelProperty(value = "地址id")
    private String addressId;
    @ApiModelProperty(value = "优惠券分类（1：购物券  2： 服务券 3 旅游卷 4：餐饮卷）")
    private String couponCateGory;
    @ApiModelProperty(value = "购物车类型")
    private String cartType;
    private String payType;

    @Data
    @Accessors(chain = true)
    @ApiModel("门店参数")
    public static class StoreData implements Serializable {
        private static final long serialVersionUID = 1L;
        private Integer delivery;
        private Integer storeId;
        private String remark;
    }

    public OrderBuyParam() {
        this.payType = "0";
    }
}