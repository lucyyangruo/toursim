package org.jeecg.b2b.collective.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 触发集采单生成 VO
 * 用于 POST /trigger 端点手动触发集采单生成
 */
@Data
public class TriggerVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "触发模式：BY_CATALOG（按目录）/ BY_ORDERS（按指定订单）", required = true)
    private String triggerMode;

    @ApiModelProperty(value = "BY_CATALOG 模式时填写，目标目录商品ID")
    private String catalogId;

    @ApiModelProperty(value = "BY_ORDERS 模式时填写，指定门店订单ID列表")
    private List<String> orderIds;

    @ApiModelProperty(value = "覆盖推荐报价，指定供应商报价ID（可选）")
    private String supplierQuoteId;

    @ApiModelProperty(value = "平台备注")
    private String remark;
}
