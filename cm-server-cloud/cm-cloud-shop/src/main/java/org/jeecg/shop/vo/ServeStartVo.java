package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author itcast
 */
@Data
@ApiModel("服务完成模型")
public class ServeStartVo {
    @ApiModelProperty("服务开始id")
    private String id;

    @ApiModelProperty("服务图片")
    private java.lang.String serveBeforeImgs;

    @ApiModelProperty("服务前说明")
    private String serveBeforeIllustrate;
}
