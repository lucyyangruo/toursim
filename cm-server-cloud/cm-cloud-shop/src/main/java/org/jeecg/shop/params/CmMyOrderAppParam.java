package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value="我的订单参数对象")
public class CmMyOrderAppParam {
    @ApiModelProperty(value = "订单类型")
    private String orderType;
    @ApiModelProperty(value = "当前页")
    private Integer pageNo;
    @ApiModelProperty(value = "页面大小")
    private Integer pageSize;
    private String userId;

    public CmMyOrderAppParam() {
        this.orderType = "all";
        this.pageNo = 1;
        this.pageSize = 10;
    }
}
