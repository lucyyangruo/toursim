package org.jeecg.b2b.store.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "门店订单详情VO")
public class StoreOrderDetailVO {

    @ApiModelProperty(value = "订单ID")
    private String id;

    @ApiModelProperty(value = "订单编号")
    private String orderNo;

    @ApiModelProperty(value = "门店ID")
    private String storeId;

    @ApiModelProperty(value = "订单状态")
    private Integer orderStatus;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "收货地址（JSON）")
    private String deliveryAddress;

    @ApiModelProperty(value = "超时时间")
    private Date expiredTime;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "订单明细")
    private List<ItemVO> items;

    @ApiModelProperty(value = "支付信息")
    private PaymentInfoVO paymentInfo;

    @Data
    @ApiModel(value = "订单明细VO")
    public static class ItemVO {
        private String id;
        private String catalogId;
        private String productName;
        private String spec;
        private String unit;
        private Integer quantity;
        private BigDecimal catalogPrice;
        private BigDecimal actualPrice;
        private BigDecimal subtotal;
        private Integer receivedQty;
    }

    @Data
    @ApiModel(value = "支付信息VO")
    public static class PaymentInfoVO {
        private String paymentId;
        private BigDecimal paymentAmount;
        private Integer paymentStatus;
        private String paymentMethod;
    }
}
