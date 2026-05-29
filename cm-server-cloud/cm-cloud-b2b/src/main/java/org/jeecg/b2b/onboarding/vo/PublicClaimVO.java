package org.jeecg.b2b.onboarding.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "B2B公开入驻认领", description = "公开入驻审核通过后的主体认领参数")
public class PublicClaimVO {

    @ApiModelProperty(value = "主体类型 SUPPLIER/STORE", required = true)
    private String merchantType;

    @ApiModelProperty(value = "主体ID", required = true)
    private String merchantId;

    @ApiModelProperty(value = "联系人手机号")
    private String phone;

    @ApiModelProperty(value = "短信验证码")
    private String smsCode;
}
