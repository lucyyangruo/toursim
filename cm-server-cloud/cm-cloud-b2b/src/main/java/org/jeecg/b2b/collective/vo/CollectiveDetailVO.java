package org.jeecg.b2b.collective.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 集采单详情 VO
 * GET /detail/{id} 返回类型
 * 包含集采单头信息、项目、以及按门店分解情况（仅管理员可见）
 */
@Data
public class CollectiveDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "集采单ID")
    private String id;

    @ApiModelProperty(value = "集采单编号")
    private String collectiveNo;

    @ApiModelProperty(value = "供应商ID")
    private String supplierId;

    @ApiModelProperty(value = "订单状态")
    private Integer orderStatus;

    @ApiModelProperty(value = "总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "订单数量")
    private Integer orderCount;

    @ApiModelProperty(value = "触发类型")
    private String triggerType;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "确认时间")
    private Date confirmTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计发货日期")
    private Date expectedDeliveryDate;

    @ApiModelProperty(value = "集采单项目列表")
    private List<ItemVO> items;

    @ApiModelProperty(value = "按门店分解情况（仅管理员可见）")
    private List<StoreBreakdownVO> storeBreakdown;

    /**
     * 集采单项目 VO
     */
    @Data
    public static class ItemVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "项目ID")
        private String id;

        @ApiModelProperty(value = "商品名称")
        private String productName;

        @ApiModelProperty(value = "单位")
        private String unit;

        @ApiModelProperty(value = "总数量")
        private Integer totalQty;

        @ApiModelProperty(value = "已发货数量")
        private Integer deliveredQty;

        @ApiModelProperty(value = "单价")
        private BigDecimal unitPrice;

        @ApiModelProperty(value = "小计金额")
        private BigDecimal subtotal;
    }

    /**
     * 按门店分解 VO
     */
    @Data
    public static class StoreBreakdownVO implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "门店ID")
        private String storeId;

        @ApiModelProperty(value = "门店名称")
        private String storeName;

        @ApiModelProperty(value = "平台目录商品ID")
        private String catalogId;

        @ApiModelProperty(value = "数量")
        private Integer quantity;

        @ApiModelProperty(value = "实际价格")
        private BigDecimal actualPrice;

        @ApiModelProperty(value = "小计金额")
        private BigDecimal subtotal;
    }
}
