package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(value = "订单售后vo")
public class OrderRefundVo {
    @ApiModelProperty(value = "主键id")
    private String id;
    @ApiModelProperty(value = "商品图片")
    private String imageId;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "订单id")
    private String orderId;
    @ApiModelProperty(value = "售后申请时间")
    private Date createTime;
    @ApiModelProperty(value = "下单时间")
    private Date orderCreateTime;
    @ApiModelProperty(value = "买家")
    private String nickName;
    @ApiModelProperty(value = "用户id")
    private String userId;
    @ApiModelProperty(value = "售后类型")
    @Dict(dicCode = "refund_type")
    private String type;
    @ApiModelProperty(value = "商家审核状态")
    @Dict(dicCode = "is_agree")
    private String isAgree;
    @ApiModelProperty(value = "用户是否发货")
    private String isUserSend;
    @ApiModelProperty(value = "商家收货状态")
    private String isReceipt;
    @ApiModelProperty(value = "售后单状态")
    @Dict(dicCode = "refund_status")
    private String status;
    @ApiModelProperty(value = "数量")
    private Integer totalNum;
    @ApiModelProperty(value = "付款价")
    private BigDecimal totalPayPrice;
    @ApiModelProperty(value = "商品名称")
    private String productName;
}
