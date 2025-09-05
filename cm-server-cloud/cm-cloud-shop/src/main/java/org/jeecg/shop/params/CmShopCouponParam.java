package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券参数对象
 */
@Data
@ApiModel(value="优惠券参数对象",description = "优惠券参数对象")
public class CmShopCouponParam {
    @ApiModelProperty(value = "优惠券名称",required = true)
    @NotBlank(message = "优惠券名称不能为空")
    private String name;
    @ApiModelProperty(value = "优惠券颜色(10蓝 20红 30紫 40黄)")
    private String color;
    @ApiModelProperty(value = "优惠券类型(10满减券 20折扣券)",required = true)
    @NotBlank(message = "优惠券类型不能为空")
    private String couponType;
    @ApiModelProperty(value = "满减券-减免金额")
    private BigDecimal reducePrice;
    @ApiModelProperty(value = "折扣券-折扣率(0-100)")
    private Integer discount;
    @ApiModelProperty(value = "最低消费金额",required = true)
    @NotNull(message = "最低消费金额不能为空")
    private BigDecimal minPrice;
    @ApiModelProperty(value = "到期类型(10领取后生效 20固定时间)",required = true)
    @NotBlank(message = "到期类型不能为空")
    private String expireType;
    @ApiModelProperty(value = "领取后生效-有效天数")
    private Integer expireDay;
    @ApiModelProperty(value = "适用范围(10全部商品 20指定商品)")
    private String applyRange;
    @ApiModelProperty(value = "限制商品id")
    private String productIds;
    @ApiModelProperty(value = "发放总数量(-1为不限制)",required = true)
    @NotNull(message = "发放总数量不能为空")
    private Integer totalNum;
    @ApiModelProperty(value = "已领取数量")
    private Integer receiveNum;
    @ApiModelProperty(value = "排序方式(数字越小越靠前)",required = true)
    @NotNull(message = "排序不能为空")
    private Integer sort;
    @ApiModelProperty(value = "是否显示领券中心，0否1是")
    private String showCenter;
    @ApiModelProperty(value = "优惠限制0不显示1不可与促销同时2不可与等级优惠同时3不可于促销和等级同时")
    private String freeLimit;
    @ApiModelProperty(value = "固定时间（开始时间-结束时间）")
    private List<String> effectiveTimeList;

    public CmShopCouponParam() {
        this.color = "10";
        this.couponType = "10";
        this.showCenter = "0";
        this.applyRange = "10";
    }
}
