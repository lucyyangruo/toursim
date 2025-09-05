package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "店员数据VO")
public class CmStoreClerk {
    @ApiModelProperty("名称")
    private String realName;
    @ApiModelProperty("头像")
    private String avatar;
}
