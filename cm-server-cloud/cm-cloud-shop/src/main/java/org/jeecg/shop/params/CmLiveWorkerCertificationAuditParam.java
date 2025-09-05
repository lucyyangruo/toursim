package org.jeecg.shop.params;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 服务人员认证参数对象
 */
@Data
@ApiModel(value="服务人员认证参数对象")
public class CmLiveWorkerCertificationAuditParam {
    @ApiModelProperty(value="id")
    private String id;
    @ApiModelProperty(value = "姓名",required = true)
    @NotBlank(message = "姓名不能为空")
    private String name;
    @ApiModelProperty(value = "身份证号",required = true)
    @NotBlank(message = "身份证号不能为空")
    private String idCardNo;
    @ApiModelProperty(value = "身份证正面",required = true)
    @NotBlank(message = "身份证正面不能为空")
    private String frontImg;
    @ApiModelProperty(value = "身份证反面",required = true)
    @NotBlank(message = "身份证反面不能为空")
    private String backImg;
    @ApiModelProperty(value = "证明资料",required = true)
    @NotBlank(message = "证明资料不能为空")
    private String certificationMaterial;
    @ApiModelProperty(value = "手机号",required = true)
    @NotBlank(message = "手机号不能为空")
    private String phoneNumber;
    @ApiModelProperty(value = "所属门店")
    private String storeId;
    @ApiModelProperty(value = "审批是否同意(1：同意 2：拒绝)")
    private String sftg;
    @ApiModelProperty(value="商户id（审批时需要传）")
    private String supplierId;
    @ApiModelProperty(value="驳回原因")
    private String rejectReason;
}
