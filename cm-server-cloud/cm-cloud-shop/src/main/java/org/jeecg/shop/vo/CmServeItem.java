package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.math.BigDecimal;

@Data
@ApiModel(value = "服务项数据VO")
public class CmServeItem {
    @ApiModelProperty("服务项id")
    private String serverId;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("价格")
    private BigDecimal price;
    @ApiModelProperty("服务标签")
    private String serviceLabel;
    @ApiModelProperty("服务描述")
    private String description;
    @ApiModelProperty("服务图片")
    private String img;
    private String serviceLabel_dictText;
}
