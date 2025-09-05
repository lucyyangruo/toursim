package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@ApiModel("服务开始模型")
public class ServeFinishedVo {
    @ApiModelProperty("服务id")
    private String id;

    @ApiModelProperty("服务完成图片")
    @NotNull(message = "请上传服务完成图片")
    @Size(min = 1, max = 3, message = "上传1-3张照片")
    private String serveAfterImgs;

    @ApiModelProperty("服务完成说明")
    private String serveAfterIllustrate;
}
