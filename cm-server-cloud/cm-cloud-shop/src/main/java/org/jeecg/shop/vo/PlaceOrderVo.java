package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Date;

@ApiModel("服务下单请求信息")
@Data
public class PlaceOrderVo {
    @ApiModelProperty(value = "服务id",required = true)
    private String serveId;

    @ApiModelProperty(value = "预约地址id",required = true)
    private String addressBookId;

    @ApiModelProperty(value = "购买数量",required = false)
    private Integer purNum;

    @ApiModelProperty(value = "预约时间",required = true)
    private Date serveStartTime;

    @ApiModelProperty(value = "优惠券id", required = false)
    private String couponId;

    @ApiModelProperty(value = "app用户id", required = false)
    private String userId;
}
