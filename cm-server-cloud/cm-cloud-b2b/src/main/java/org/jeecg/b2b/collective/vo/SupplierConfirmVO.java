package org.jeecg.b2b.collective.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 供应商确认集采单 VO
 * PUT /supplier/confirm/{id} 请求体
 * 用于供应商接受集采单
 */
@Data
public class SupplierConfirmVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "集采单ID", required = true)
    private String collectiveOrderId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计发货日期")
    private Date expectedDeliveryDate;

    @ApiModelProperty(value = "供应商备注")
    private String remark;
}
