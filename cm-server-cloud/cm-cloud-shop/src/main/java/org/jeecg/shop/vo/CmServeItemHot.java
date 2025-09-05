package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;

import java.math.BigDecimal;



@Data
@ApiModel(value = "热门服务项数据VO")
public class CmServeItemHot {
    @ApiModelProperty("主键id")
    private String id;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("价格")
    private BigDecimal price;
    @ApiModelProperty("服务图片")
    private String serviceImg;
    @ApiModelProperty("服务标签")
    private String serviceLabel;
    private String serviceLabel_dictText;
    @ApiModelProperty(value = "服务数量单位")
    @Dict(dicCode = "unit")
    private Integer unit;
    @ApiModelProperty(value = "服务描述")
    private String description;
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
    @ApiModelProperty("距离")
    private Double distance;
    @ApiModelProperty("坐标")
    private String coordinate;
}