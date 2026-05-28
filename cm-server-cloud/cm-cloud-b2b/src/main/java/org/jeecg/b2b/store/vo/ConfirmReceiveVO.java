package org.jeecg.b2b.store.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "收货确认VO")
public class ConfirmReceiveVO {

    @ApiModelProperty(value = "发货单ID", required = true)
    private String deliveryId;

    @ApiModelProperty(value = "实际收货数量", required = true)
    private Integer receivedQty;

    @ApiModelProperty(value = "收货备注（如破损情况）")
    private String receiveRemark;
}
