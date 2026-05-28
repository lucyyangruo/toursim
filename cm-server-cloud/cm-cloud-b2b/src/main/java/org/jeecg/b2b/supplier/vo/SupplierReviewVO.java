package org.jeecg.b2b.supplier.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "供应商审核VO")
public class SupplierReviewVO {

    @NotBlank(message = "供应商ID不能为空")
    @ApiModelProperty(value = "供应商ID", required = true)
    private String id;

    @NotNull(message = "审核状态不能为空")
    @ApiModelProperty(value = "审核状态 1=通过 2=拒绝", required = true)
    private Integer status;

    @ApiModelProperty(value = "审核备注")
    private String reviewRemark;
}
