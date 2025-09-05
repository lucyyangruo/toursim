package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 服务类型参数对象
 */
@Data
@ApiModel(value="服务类型参数对象")
public class CmLiveServeTypeParam {
    @ApiModelProperty(value = "服务类型编码",required = true)
    @NotBlank(message = "服务类型编码不能为空")
    private String code;
    @ApiModelProperty(value = "服务类型名称",required = true)
    @NotBlank(message = "服务类型名称不能为空")
    private String name;
    @ApiModelProperty(value = "服务类型图标",required = true)
    @NotBlank(message = "服务类型图标不能为空")
    private String serveTypeIcon;
    @ApiModelProperty(value = "服务类型图片",required = true)
    @NotBlank(message = "服务类型图片不能为空")
    private String img;
    @ApiModelProperty(value = "排序",required = true)
    @NotNull(message = "排序不能为空")
    private Integer sortNum;
}
