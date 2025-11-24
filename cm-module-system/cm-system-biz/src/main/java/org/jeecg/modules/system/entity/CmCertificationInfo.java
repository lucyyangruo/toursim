package org.jeecg.modules.system.entity;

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
 * @Description: cm_certification_info
 * @Author: jeecg-boot
 * @Date:   2025-09-12
 * @Version: V1.0
 */
@Data
@TableName("cm_certification_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_certification_info对象", description="cm_certification_info")
public class CmCertificationInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**认证类型*/
	@Excel(name = "认证类型", width = 15)
    @ApiModelProperty(value = "认证类型")
    @Dict(dicCode = "certification_type")
    private String certificationType;
	/**名称*/
	@Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String name;
	/**logo*/
	@Excel(name = "logo", width = 15)
    @ApiModelProperty(value = "logo")
    private String logo;
	/**营业执照*/
	@Excel(name = "营业执照", width = 15)
    @ApiModelProperty(value = "营业执照")
    private String businessLicense;
	/**主营类别*/
	@Excel(name = "主营类别", width = 15)
    @ApiModelProperty(value = "主营类别")
    @Dict(dicCode = "business_type")
    private String mainBusinessCategory;
	/**店铺类别*/
	@Excel(name = "店铺类别", width = 15)
    @ApiModelProperty(value = "店铺类别")
    @Dict(dicCode = "store_type")
    private String storeType;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private String contacts;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private String telephone;
	/**联系地址*/
	@Excel(name = "联系地址", width = 15)
    @ApiModelProperty(value = "联系地址")
    private String contactAddress;
	/**联系地址*/
	@Excel(name = "银行账号", width = 15)
    @ApiModelProperty(value = "银行账号")
    private String bankAccount;
	/**联系地址*/
	@Excel(name = "开户行", width = 15)
    @ApiModelProperty(value = "开户行")
    @Dict(dicCode = "opening_bank")
    private String openingBank;
	/**联系地址*/
	@Excel(name = "开户行号", width = 15)
    @ApiModelProperty(value = "开户行号")
    private String openingBankAccount;
	/**简介*/
	@Excel(name = "简介", width = 15)
    @ApiModelProperty(value = "简介")
    private String introduction;
	/**店铺照片*/
	@Excel(name = "店铺照片", width = 15)
    @ApiModelProperty(value = "店铺照片")
    private String photo;
	/**地图地址*/
	@Excel(name = "地图地址", width = 15)
    @ApiModelProperty(value = "地图地址")
    private String mapAddress;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "state")
    private String state;
    /**驳回原因*/
    @Excel(name = "驳回原因", width = 15)
    @ApiModelProperty(value = "驳回原因")
    @TableField(updateStrategy=FieldStrategy.IGNORED)
    private String rejectReason;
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
    private Integer revenueSplit;
    @ApiModelProperty(value = "开户状态")
    private String openAccountState;
    @ApiModelProperty(value = "审核时间")
    private String openAccountAuditTime;
    @ApiModelProperty(value = "失败原因")
    private String openAccountAuditResult;
    @ApiModelProperty(value = "人工审核备注")
    private String remark;
}
