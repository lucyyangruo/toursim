

package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmLiveOrders;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * 微信小程序登录参数
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "订单参数对象", description = "订单参数对象")
public class OrderServeVo extends CmLiveOrders {
    /**服务人员电话*/
    @ApiModelProperty(value = "服务人员电话")
    private java.lang.String serveUserPhone;
    /**服务人员电话*/
    @ApiModelProperty(value = "服务人员姓名")
    private java.lang.String serveUserName;
    /**门店电话*/
    @ApiModelProperty(value = "门店电话")
    private java.lang.String storePhone;
}
