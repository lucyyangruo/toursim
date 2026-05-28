package org.jeecg.b2b.store.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "门店下单VO")
public class StoreOrderCreateVO {

    @ApiModelProperty(value = "门店ID", required = true)
    private String storeId;

    @ApiModelProperty(value = "收货地址", required = true)
    private DeliveryAddressVO deliveryAddress;

    @ApiModelProperty(value = "门店备注")
    private String remark;

    @ApiModelProperty(value = "订单明细", required = true)
    private List<OrderItemVO> items;

    @Data
    @ApiModel(value = "收货地址VO")
    public static class DeliveryAddressVO {
        @ApiModelProperty(value = "收货人姓名")
        private String recipientName;
        @ApiModelProperty(value = "收货人电话")
        private String recipientPhone;
        @ApiModelProperty(value = "省份")
        private String province;
        @ApiModelProperty(value = "城市")
        private String city;
        @ApiModelProperty(value = "详细地址")
        private String address;
    }

    @Data
    @ApiModel(value = "订单明细VO")
    public static class OrderItemVO {
        @ApiModelProperty(value = "平台目录商品ID", required = true)
        private String catalogId;
        @ApiModelProperty(value = "购买数量", required = true)
        private Integer quantity;
    }
}
