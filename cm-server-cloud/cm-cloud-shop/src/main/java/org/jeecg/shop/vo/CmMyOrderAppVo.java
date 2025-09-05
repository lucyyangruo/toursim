package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.shop.entity.CmShopOrderProduct;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value="我的订单vo")
public class CmMyOrderAppVo {
    @ApiModelProperty(value = "订单id")
    private String id;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "商品总金额(不含优惠折扣)")
    private BigDecimal totalPrice;
    @ApiModelProperty(value = "订单金额(含优惠折扣)")
    private BigDecimal orderPrice;
    @ApiModelProperty(value = "实际付款金额")
    private BigDecimal payPrice;
    @ApiModelProperty(value = "订单状态10=>进行中，20=>已经取消，30=>已完成")
    @Dict(dicCode = "order_status")
    private String orderStatus;
    @ApiModelProperty(value = "订单标识（shop：商品，restaurant：餐饮，live：生活服务）")
    private String orderFlag;
    @ApiModelProperty(value = "订单商品信息")
    private List<CmShopOrderProduct> orderProductList;
    @ApiModelProperty(value = "订单标签")
    private String orderLabel;
    @ApiModelProperty(value = "付款状态(10未付款 20已付款)")
    @Dict(dicCode = "pay_status")
    private String payStatus;
    @ApiModelProperty(value = "发货状态(10未发货 20已发货)")
    @Dict(dicCode = "delivery_status")
    private String deliveryStatus;
    @Dict(dicCode = "receipt_status")
    private String receiptStatus;
}
