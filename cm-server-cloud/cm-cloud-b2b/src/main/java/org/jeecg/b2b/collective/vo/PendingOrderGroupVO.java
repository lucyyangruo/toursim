package org.jeecg.b2b.collective.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 待采购订单分组 VO
 * 按目录聚合已支付的门店订单项
 */
@Data
public class PendingOrderGroupVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "平台目录商品ID")
    private String catalogId;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "汇总待采购数量（多门店求和）")
    private Integer totalQty;

    @ApiModelProperty(value = "涉及门店数量")
    private Integer storeCount;

    @ApiModelProperty(value = "涉及订单数量")
    private Integer orderCount;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "最早订单支付时间")
    private Date earliestOrderTime;

    @ApiModelProperty(value = "推荐报价ID（来自平台目录 preferredQuoteId）")
    private String preferredQuoteId;

    @ApiModelProperty(value = "供应商ID（来自推荐报价）")
    private String supplierId;
}
