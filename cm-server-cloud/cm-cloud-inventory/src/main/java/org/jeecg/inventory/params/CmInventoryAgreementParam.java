package org.jeecg.inventory.params;

import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: cm_inventory_agreement_param
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_agreement_param对象", description="协议参数对象")
public class CmInventoryAgreementParam implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
    @ApiModelProperty(value = "id")
    private String id;
	/**供应商id*/
    @ApiModelProperty(value = "供应商id")
    private String supplierId;
    /**供应商名称*/
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**协议名称*/
    @ApiModelProperty(value = "协议名称")
    private String agreementName;
	/**合作类型*/
    @ApiModelProperty(value = "合作类型")
    @Dict(dicCode = "cooperationType")
    private String contractType;
	/**签订日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "签订日期")
    private Date signDate;
	/**签订地点*/
    @ApiModelProperty(value = "签订地点")
    private String signAddress;
	/**我方签订主体*/
    @ApiModelProperty(value = "我方签订主体")
    private String ourParty;
	/**供应商签订主体*/
    @ApiModelProperty(value = "供应商签订主体")
    private String supplierParty;
	/**附件*/
    @ApiModelProperty(value = "附件")
    private String attachment;
	/**协议说明*/
    @ApiModelProperty(value = "协议说明")
    private String remark;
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
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    private Integer delFlag;
}
