package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeecg.shop.entity.CmShopOrderProduct;
import org.jeecg.shop.entity.CmShopOrderRefundAddress;
import org.jeecg.shop.entity.CmShopSupplier;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "订单售后详情vo")
public class OrderRefundDetail {
    @ApiModelProperty(value = "主键id")
    private String id;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单id")
    private String orderId;
    @ApiModelProperty(value = "买家")
    private String nickName;
    @ApiModelProperty(value = "售后类型")
    private String type;
    private String type_dictText;
    @ApiModelProperty(value = "处理状态")
    private String status;
    private String status_dictText;
    @ApiModelProperty(value = "商品信息")
    private CmShopOrderProduct orderProduct;
    @ApiModelProperty(value = "用户申请原因")
    private String applyDesc;
    @ApiModelProperty(value = "商家审核状态")
    private String isAgree;
    @ApiModelProperty(value = "退货地址信息")
    private CmShopOrderRefundAddress address;
    @ApiModelProperty(value = "退款金额")
    private String refundMoney;
    @ApiModelProperty(value = "商家拒绝原因")
    private String refuseDesc;
    @ApiModelProperty(value = "用户物流公司")
    private String expressName;
    @ApiModelProperty(value = "用户物流单号")
    private String expressNo;
    @ApiModelProperty(value = "平台物流公司")
    private String sendExpressName;
    @ApiModelProperty(value = "平台物流单号")
    private String sendExpressNo;
    @ApiModelProperty(value = "发货时间")
    private String deliverTime;
    @ApiModelProperty(value = "用户发货状态")
    private String isUserSend;
    private String isUserSend_dictText;
    @ApiModelProperty(value = "发货时间")
    private String sendTime;
    @ApiModelProperty(value = "商家收货状态")
    private String isReceipt;
    private String isReceipt_dictText;
    @ApiModelProperty(value = "审核状态")
    private String isAgree_dictText;
    @ApiModelProperty(value = "商户信息")
    private CmShopSupplier supplierInfo;
    @ApiModelProperty(value = "平台是否发货")
    private String isPlateSend;
}
