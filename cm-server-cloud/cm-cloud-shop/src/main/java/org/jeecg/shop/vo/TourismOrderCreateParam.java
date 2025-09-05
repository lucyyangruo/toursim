package org.jeecg.shop.vo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmShopUser;

import java.io.Serializable;

/**
 * 微信小程序登录参数
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "创建订单参数对象", description = "创建订单参数对象")
public class TourismOrderCreateParam implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("用户")
    private CmShopUser user;

    @ApiModelProperty("参数")
    private TourismParam orderBuyParam;

    @ApiModelProperty("订单来源")
    private OrderSource orderSource;

    @ApiModelProperty("订单数据")
    private CommonOrderData commonOrderData;

    @ApiModelProperty("供应商")
    private SupplierBuyVo supplier;

}
