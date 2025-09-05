

package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.shop.entity.CmLiveOrders;

/**
 * 分配人员参数对象
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "分配人员参数对象", description = "分配人员参数对象")
public class AllocationVo extends CmLiveOrders {
    /**服务人员id*/
    @ApiModelProperty(value = "服务人员id")
    private String serveUserId;
    /**服务单id*/
    @ApiModelProperty(value = "服务单id")
    private String serceId;
}
