package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 服务信息参数对象
 */
@Data
@ApiModel(value="服务信息参数对象")
public class CmLiveServeParam {
    @ApiModelProperty(value = "服务id")
    private String id;
    @ApiModelProperty(value = "服务项id",required = true)
    @NotBlank(message = "服务项id不能为空")
    private String serveItemId;
    @ApiModelProperty(value = "售卖状态，0：草稿，1下架，2上架")
    @NotBlank(message = "售卖状态不能为空")
    private String saleStatus;
    @ApiModelProperty(value = "价格（默认服务项读取价格为参考价格，可自行修改）",required = true)
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    @ApiModelProperty(value = "是否为热门，0非热门，1热门")
    private String isHot;

    public CmLiveServeParam() {
        this.isHot = "0";
        this.saleStatus = "0";
    }
}
