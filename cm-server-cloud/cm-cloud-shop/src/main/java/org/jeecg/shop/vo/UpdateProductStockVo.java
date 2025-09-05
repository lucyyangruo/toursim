package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmShopProductSku;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel("商品减库存vo")
public class UpdateProductStockVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("产品id")
    private String productId;

    @ApiModelProperty("库存计算方式(10下单减库存 20付款减库存)")
    private String deductStockType;

    @ApiModelProperty("购买数量")
    private Integer totalNum;

    @ApiModelProperty("购买规格")
    private String specSkuId;

    @ApiModelProperty("订单商品sku来源id")
    private String skuSourceId;

    @ApiModelProperty("拼团等的拼团订单id")
    private String billSourceId;

    @ApiModelProperty("订单Id")
    private String orderProductId;

    @ApiModelProperty("用户id")
    private String userId;

    @ApiModelProperty("订单id")
    private String orderId;

    private CmShopProductSku shopSku;
}
