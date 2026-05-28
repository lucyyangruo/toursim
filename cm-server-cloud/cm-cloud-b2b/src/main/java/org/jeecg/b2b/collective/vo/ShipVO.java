package org.jeecg.b2b.collective.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * 发货 VO
 * POST /delivery/ship 请求体
 * 用于供应商记录发货信息
 */
@Data
public class ShipVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "发货单ID", required = true)
    private String deliveryId;

    @ApiModelProperty(value = "物流公司", required = true)
    private String logisticsCompany;

    @ApiModelProperty(value = "快递/物流单号", required = true)
    private String trackingNo;

    @ApiModelProperty(value = "发货备注")
    private String remark;
}
