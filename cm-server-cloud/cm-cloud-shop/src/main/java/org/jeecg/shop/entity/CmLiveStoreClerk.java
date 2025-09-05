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
 * @Description: cm_live_store_clerk
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
@Data
@TableName("cm_live_store_clerk")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_store_clerk对象", description="cm_live_store_clerk")
public class CmLiveStoreClerk implements Serializable {
    private static final long serialVersionUID = 1L;

	/**店员id*/
	@Excel(name = "店员id", width = 15)
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "店员id")
    private java.lang.String id;
	/**所属门店id*/
	@Excel(name = "所属门店", width = 15)
    @ApiModelProperty(value = "所属门店")
    @Dict(dictTable = "cm_live_store", dicText = "store_name", dicCode = "id",ds = "slave")
    private java.lang.String storeId;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    @Dict(dictTable = "cm_live_serve_provider", dicText = "name", dicCode = "id",ds = "slave")
    private java.lang.String userId;
	/**店员姓名*/
	@Excel(name = "店员姓名", width = 15)
    @ApiModelProperty(value = "店员姓名")
    private java.lang.String realName;
	/**手机号*/
	@Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private java.lang.String mobile;
	/**状态(0禁用 1启用)*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "cm_qy_status")
    private java.lang.String status;
	/**商户id*/
	@Excel(name = "商户id", width = 15)
    @ApiModelProperty(value = "商户id")
    private java.lang.String shopSupplierId;
	/**小程序id*/
	@Excel(name = "小程序id", width = 15)
    @ApiModelProperty(value = "小程序id")
    private java.lang.String appId;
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
//    vo
    @TableField(exist = false)
    private java.lang.String avatar;
    @TableField(exist = false)
    @Dict(dicCode = "yn")
    private java.lang.String orderStatus;
    @TableField(exist = false)
    private java.lang.String code;
}
