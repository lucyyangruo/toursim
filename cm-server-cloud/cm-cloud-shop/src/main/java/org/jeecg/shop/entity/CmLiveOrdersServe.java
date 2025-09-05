package org.jeecg.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: 服务单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
@Data
@TableName("cm_live_orders_serve")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_orders_serve对象", description="服务单信息")
public class CmLiveOrdersServe implements Serializable {
    private static final long serialVersionUID = 1L;

	/**任务id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "任务id")
    private java.lang.String id;
	/**属于哪个用户*/
	@Excel(name = "属于哪个用户", width = 15)
    @ApiModelProperty(value = "属于哪个用户")
    private java.lang.String userId;
	/**服务人员或服务机构id*/
	@Excel(name = "服务人员或服务机构id", width = 15)
    @ApiModelProperty(value = "服务人员或服务机构id")
    private java.lang.String serveProviderId;
    /**服务人员名称*/
    @TableField(exist = false)
    private java.lang.String serveProviderName;
	/**服务者类型，2：服务端服务，3：机构端服务*/
	@Excel(name = "服务者类型，2：服务端服务，3：机构端服务", width = 15)
    @ApiModelProperty(value = "服务者类型，2：服务端服务，3：机构端服务")
    private java.lang.String serveProviderType;
	/**机构服务人员id*/
	@Excel(name = "机构服务人员id", width = 15)
    @ApiModelProperty(value = "机构服务人员id")
    private java.lang.String institutionStaffId;
	/**订单id*/
	@Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private java.lang.String ordersId;
	/**订单来源类型，1：抢单，2：派单*/
	@Excel(name = "订单来源类型，1：抢单，2：派单", width = 15)
    @ApiModelProperty(value = "订单来源类型，1：抢单，2：派单")
    private java.lang.String ordersOriginType;
	/**城市编码*/
	@Excel(name = "城市编码", width = 15)
    @ApiModelProperty(value = "城市编码")
    private java.lang.String cityCode;
	/**服务分类id*/
	@Excel(name = "服务分类id", width = 15)
    @ApiModelProperty(value = "服务分类id")
    private java.lang.String serveTypeId;
	/**预约时间*/
	@Excel(name = "预约时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "预约时间")
    private LocalDateTime serveStartTime;
	/**服务项id*/
	@Excel(name = "服务项id", width = 15)
    @ApiModelProperty(value = "服务项id")
    private java.lang.String serveItemId;
	/**服务状态*/
	@Excel(name = "服务状态", width = 15)
    @ApiModelProperty(value = "服务状态")
    @Dict(dicCode = "live_serve_status")
    private java.lang.String serveStatus;
	/**结算状态，0：不可结算，1：待结算，2：结算完成*/
	@Excel(name = "结算状态，0：不可结算，1：待结算，2：结算完成", width = 15)
    @ApiModelProperty(value = "结算状态，0：不可结算，1：待结算，2：结算完成")
    private java.lang.String settlementStatus;
	/**实际服务开始时间*/
	@Excel(name = "实际服务开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "实际服务开始时间")
    private java.util.Date realServeStartTime;
	/**实际服务完结时间*/
	@Excel(name = "实际服务完结时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "实际服务完结时间")
    private java.util.Date realServeEndTime;
	/**服务前照片*/
	@Excel(name = "服务前照片", width = 15)
    @ApiModelProperty(value = "服务前照片")
    private java.lang.String serveBeforeImgs;
	/**服务后照片*/
	@Excel(name = "服务后照片", width = 15)
    @ApiModelProperty(value = "服务后照片")
    private java.lang.String serveAfterImgs;
	/**serveItemImg*/
	@Excel(name = "serveItemImg", width = 15)
    @ApiModelProperty(value = "serveItemImg")
    private List<String> serveItemImg;
	/**服务前说明*/
	@Excel(name = "服务前说明", width = 15)
    @ApiModelProperty(value = "服务前说明")
    private java.lang.String serveBeforeIllustrate;
	/**服务后说明*/
	@Excel(name = "服务后说明", width = 15)
    @ApiModelProperty(value = "服务后说明")
    private java.lang.String serveAfterIllustrate;
	/**取消时间,可以是退单，可以是取消时间*/
	@Excel(name = "取消时间,可以是退单，可以是取消时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "取消时间,可以是退单，可以是取消时间")
    private java.util.Date cancelTime;
	/**订单金额*/
	@Excel(name = "订单金额", width = 15)
    @ApiModelProperty(value = "订单金额")
    private java.math.BigDecimal ordersAmount;
    /**取消原因*/
	@Excel(name = "取消原因", width = 15)
    @ApiModelProperty(value = "取消原因")
    private String cancelReason;
	/**购买数量*/
	@Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private java.lang.Integer purNum;
	/**排序字段（serve_start_time（秒级时间戳）+订单id（后6位））*/
	@Excel(name = "排序字段（serve_start_time（秒级时间戳）+订单id（后6位））", width = 15)
    @ApiModelProperty(value = "排序字段（serve_start_time（秒级时间戳）+订单id（后6位））")
    private java.lang.Integer sortBy;
	/**服务端/机构端是否展示，1：展示，0：隐藏*/
	@Excel(name = "服务端/机构端是否展示，1：展示，0：隐藏", width = 15)
    @ApiModelProperty(value = "服务端/机构端是否展示，1：展示，0：隐藏")
    private java.lang.Integer display;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private java.lang.String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
	/**0表示未删除,1表示删除*/
	@Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private java.lang.Integer delFlag;
    /**门店名称*/
    @TableField(exist = false)
    private java.lang.String storeName;
    /**门店电话*/
    @TableField(exist = false)
    private java.lang.String storePhone;
    /**订单编号*/
    @TableField(exist = false)
    private java.lang.String orderNo;
    @TableField(exist = false)
    private java.lang.String serveTypeName;
    @TableField(exist = false)
    private java.lang.String serveItemName;
}
