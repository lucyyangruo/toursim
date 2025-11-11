package org.jeecg.demand.entity;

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
 * @Description: 供应市场
 * @Author: jeecg-boot
 * @Date:   2025-09-10
 * @Version: V1.0
 */
@Data
@TableName("cm_demand_supply_market")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_demand_supply_market对象", description="供应市场")
public class CmDemandSupplyMarket implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**供应标题*/
	@Excel(name = "供应标题", width = 15)
    @ApiModelProperty(value = "供应标题")
    private String title;
	/**详细内容*/
	@Excel(name = "详细内容", width = 15)
    @ApiModelProperty(value = "详细内容")
    private String content;
	/**图片*/
	@Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private String picture;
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
    private String category;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private String contact;

    /**报价类型*/
    @Excel(name = "报价类型", width = 15)
    @ApiModelProperty(value = "报价类型")
    @Dict(dicCode = "quotation_type")
    private String quotationType;
	/**报价*/
	@Excel(name = "报价", width = 15)
    @ApiModelProperty(value = "报价")
    private BigDecimal quotation;
	/**有效期限类型*/
	@Excel(name = "有效期限类型", width = 15)
    @ApiModelProperty(value = "有效期限类型")
    @Dict(dicCode = "expiration_type")
    private String expiryDateType;
	/**有效期限*/
	@Excel(name = "有效期限", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "有效期限")
    private Date expiryDate;
//    private Date expiryDate;
	/**所属单位*/
	@Excel(name = "所属单位", width = 15)
    @ApiModelProperty(value = "所属单位")
    private String unit;
    /**所属单位*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "demand_state")
    private String supplyState;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
	/**0表示未删除,1表示删除*/
	@Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private Integer delFlag;

    @TableField(exist = false)
    private String addType;
}
