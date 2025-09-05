package org.jeecg.shop.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 服务信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
@Data
@TableName("cm_live_serve")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_serve对象", description="服务信息")
public class CmLiveServe implements Serializable {
    private static final long serialVersionUID = 1L;

	/**服务id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "服务id")
    private java.lang.String id;
	/**服务项id*/
	@Excel(name = "服务项id", width = 15, dictTable = "cm_live_serve_item", dicText = "name", dicCode = "id")
	@Dict(dictTable = "cm_live_serve_item", dicText = "name", dicCode = "id", ds = "slave")
    @ApiModelProperty(value = "服务项id")
    private java.lang.String serveItemId;
	/**售卖状态，0：草稿，1下架，2上架*/
	@Excel(name = "售卖状态", width = 15, dicCode = "cm_sale_status")
	@Dict(dicCode = "cm_sale_status")
    @ApiModelProperty(value = "售卖状态，0：草稿，1下架，2上架")
    private java.lang.String saleStatus;
	/**价格*/
	@Excel(name = "价格", width = 15)
    @ApiModelProperty(value = "价格")
    private java.math.BigDecimal price;
	/**是否为热门，0非热门，1热门*/
	@Excel(name = "是否为热门，0非热门，1热门", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否为热门，0非热门，1热门")
    private java.lang.String isHot;
	/**更新为热门的时间戳*/
	@Excel(name = "更新为热门的时间戳", width = 15)
    @ApiModelProperty(value = "更新为热门的时间戳")
    private java.lang.Integer hotTimeStamp;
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
    /**商户id*/
    @Excel(name = "商户id", width = 15)
    @ApiModelProperty(value = "商户id")
    private java.lang.String shopSupplierId;
    /**门店id*/
    @Excel(name = "门店id", width = 15)
    @ApiModelProperty(value = "门店id")
    private java.lang.String storeId;
    /**服务类型id*/
    @TableField(exist = false)
    private String serviceTypeId;
    /**服务项名称*/
    @TableField(exist = false)
    private String serveItemName;
    /**服务类型名称*/
    @TableField(exist = false)
    private String serviceTypeName;
    /**服务类型图片*/
    @TableField(exist = false)
    private String serveItemImg;
    /**商家id*/
    @TableField(exist = false)
    private String unit;
    /**服务详情图片*/
    @TableField(exist = false)
    private String detailImg;
    @ApiModelProperty(value = "联系电话")
    @TableField(exist = false)
    private String contactPhone;
    @ApiModelProperty(value = "联系电话")
    @TableField(exist = false)
    private String serviceLabel_dictText;
    @ApiModelProperty(value = "服务描述")
    @TableField(exist = false)
    private String description;
}
