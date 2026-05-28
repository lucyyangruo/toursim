package org.jeecg.b2b.store.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "门店审核VO")
public class StoreReviewVO {

    @ApiModelProperty(value = "门店ID", required = true)
    private String id;

    @ApiModelProperty(value = "审核结果 1=通过 2=拒绝", required = true)
    private Integer status;

    @ApiModelProperty(value = "审核备注")
    private String reviewRemark;

    @ApiModelProperty(value = "审核人")
    private String reviewer;
}
