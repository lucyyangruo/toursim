package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 服务人员认证审批参数对象
 */
@Data
@ApiModel(value="服务人员认证审批参数对象")
public class CmAuditParam {
    @ApiModelProperty(value="id",required = true)
    @NotBlank(message = "id不能为空")
    private String id;
    @ApiModelProperty(value = "审批是否同意(1：同意 2：拒绝)",required = true)
    @NotNull(message = "审批是否同意不能为空")
    private String sftg;
    @ApiModelProperty(value="驳回原因")
    private String rejectReason;
}
