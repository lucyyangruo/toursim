package org.jeecg.demand.params;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
import java.util.Date;

/**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_demand_demand参数对象", description="cm_demand_demand参数对象")
public class CmDemandDemandParam implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
    @ApiModelProperty(value = "id")
    private String id;
	/**所属活动*/
	@Excel(name = "所属活动", width = 15)
    @ApiModelProperty(value = "所属活动")
    private String activityId;
	/**需求标题*/
	@Excel(name = "需求标题", width = 15)
    @ApiModelProperty(value = "需求标题")
    private String demandTitle;
	/**需求内容*/
	@Excel(name = "需求内容", width = 15)
    @ApiModelProperty(value = "需求内容")
    private String demandContent;
	/**需求类型*/
	@Excel(name = "需求类型", width = 15)
    @ApiModelProperty(value = "需求类型")
    @Dict(dicCode = "industry_type")
    private String demandType;

    /**报价类型*/
    @Excel(name = "报价类型", width = 15)
    @ApiModelProperty(value = "报价类型")
    @Dict(dicCode = "quotation_type")
    private String quotationType;
    /**服务类型*/
    @Excel(name = "服务类型", width = 15)
    @ApiModelProperty(value = "服务类型")
    @Dict(dicCode = "service_type")
    private String serviceType;
	/**预算*/
	@Excel(name = "预算", width = 15)
    @ApiModelProperty(value = "预算")
    private String demandBudget;
	/**有效期类型*/
	@Excel(name = "有效期类型", width = 15)
    @ApiModelProperty(value = "有效期类型")
    @Dict(dicCode = "expiration_type")
    private String expiryDateType;
	/**开始时间*/
	@Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "开始时间")
    private Date startDate;
	/**结束时间*/
	@Excel(name = "结束时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "结束时间")
    private Date endDate;
	/**联系方式*/
	@Excel(name = "联系方式", width = 15)
    @ApiModelProperty(value = "联系方式")
    private String contact;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private String contactName;
	/**附件*/
	@Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    private String attachment;
	/**发布人*/
	@Excel(name = "发布人", width = 15)
    @ApiModelProperty(value = "发布人")
    private String publisher;
	/**发布人*/
	@Excel(name = "审批状态", width = 15)
    @ApiModelProperty(value = "审批状态")
    @Dict(dicCode = "demand_state")
    private String approvalStatus;
	/**发布人*/
	@Excel(name = "审批意见", width = 15)
    @ApiModelProperty(value = "审批意见")
    private String remark;
    /**需求状态*/
    @Excel(name = "需求状态", width = 15)
    @ApiModelProperty(value = "需求状态")
    @Dict(dicCode = "demandState")
    private String demandState;

    /**活动名称*/
    @Excel(name = "活动名称", width = 15)
    @ApiModelProperty(value = "活动名称")
    private String activityTitle;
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

    /**申报意向状态*/
    @Excel(name = "申报意向状态", width = 15)
    @ApiModelProperty(value = "申报意向状态")
    @Dict(dicCode = "supplier_state")
    private String listedFlag;

    /**申报意向id*/
    private String supplierId;

}
