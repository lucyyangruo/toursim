

package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmLiveOrders;

import javax.validation.constraints.NotNull;

/**
 * 取消服务参数对象
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "取消服务参数对象", description = "取消服务参数对象")
public class CancelServeOrderVo extends CmLiveOrders {
    /**服务单id*/
    @ApiModelProperty(value = "服务单id")
    private String serveId;
    /**取消原因*/
    @ApiModelProperty(value = "取消原因",required = true)
    private String cancelReason;
}
