package org.jeecg.demand.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
@Data
@TableName("cm_demand_demand_market")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_demand_demand_market对象", description="cm_demand_demand_market")
public class CmDemandDemandMarket implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**需求标题*/
	@Excel(name = "需求标题", width = 15)
    @ApiModelProperty(value = "需求标题")
    private java.lang.String title;
	/**详细内容*/
	@Excel(name = "详细内容", width = 15)
    @ApiModelProperty(value = "详细内容")
    private java.lang.String content;
	/**图片*/
	@Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private java.lang.String picture;
    /**服务类型*/
    @Excel(name = "发布类型", width = 15)
    @ApiModelProperty(value = "发布类型")
    @Dict(dicCode = "release_type")
    private String releaseType;
    /**服务类型*/
    @Excel(name = "服务类型", width = 15)
    @ApiModelProperty(value = "服务类型")
    @Dict(dicCode = "service_type")
    private String serviceType;
	/**所属分类*/
	@Excel(name = "所属分类", width = 15)
    @ApiModelProperty(value = "所属分类")
    @Dict(dicCode = "industry_type")
    private java.lang.String category;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private java.lang.String contact;
	/**报价类型（字典）*/
	@Excel(name = "报价类型（字典）", width = 15)
    @ApiModelProperty(value = "报价类型（字典）")
    @Dict(dicCode = "quotation_type")
    private java.lang.String quotationType;
	/**预算报价*/
	@Excel(name = "预算报价", width = 15)
    @ApiModelProperty(value = "预算报价")
    private java.math.BigDecimal quotation;
	/**有效期限类型（字典）*/
	@Excel(name = "有效期限类型（字典）", width = 15)
    @ApiModelProperty(value = "有效期限类型（字典）")
    @Dict(dicCode = "expiration_type")
    private java.lang.String expiryDateType;
	/**有效期限*/
	@Excel(name = "有效期限", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "有效期限")
    private java.util.Date expiryDate;
	/**所属单位*/
	@Excel(name = "所属单位", width = 15)
    @ApiModelProperty(value = "所属单位")
    private java.lang.String unit;
	/**状态（字典）*/
	@Excel(name = "状态（字典）", width = 15)
    @ApiModelProperty(value = "状态（字典）")
    @Dict(dicCode = "demand_state")
    private java.lang.String demandState;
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
}
