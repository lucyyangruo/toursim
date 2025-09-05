package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 服务项目参数对象
 */
@Data
@ApiModel(value="服务项目参数对象")
public class CmLiveServeItemParam {
    @ApiModelProperty(value = "服务项id")
    private String id;
    @ApiModelProperty(value = "服务编码",required = true)
    @NotBlank(message = "服务编码不能为空")
    private String code;
    @ApiModelProperty(value = "服务类型id",required = true)
    @NotBlank(message = "服务类型id不能为空")
    private String serveTypeId;
    @ApiModelProperty(value = "服务名称",required = true)
    @NotBlank(message = "服务名称不能为空")
    private String name;
    @ApiModelProperty(value = "服务图标",required = true)
    @NotBlank(message = "服务图标不能为空")
    private String serveItemIcon;
    @ApiModelProperty(value = "服务图片",required = true)
    @NotBlank(message = "服务项图片不能为空")
    private String img;
    @ApiModelProperty(value = "服务数量单位",required = true)
    @NotNull(message = "服务数量单位不能为空")
    private Integer unit;
    @ApiModelProperty(value = "服务描述",required = true)
    @NotBlank(message = "服务描述不能为空")
    private String description;
    @ApiModelProperty(value = "服务详图",required = true)
    @NotBlank(message = "服务详图不能为空")
    private String detailImg;
    @ApiModelProperty(value = "参考价格",required = true)
    @NotNull(message = "参考价格不能为空")
    private BigDecimal referencePrice;
    @ApiModelProperty(value = "排序")
    private Integer sortNum;
}
