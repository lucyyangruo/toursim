package org.jeecg.shop.entity;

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
 * @Description: cm_live_serve_provider
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
@Data
@TableName("cm_live_serve_provider")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_serve_provider对象", description="cm_live_serve_provider")
public class CmLiveServeProvider implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**编号*/
	@Excel(name = "编号", width = 15)
    @ApiModelProperty(value = "编号")
    private java.lang.String code;
	/**姓名*/
	@Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private java.lang.String name;
	/**电话*/
	@Excel(name = "电话", width = 15)
    @ApiModelProperty(value = "电话")
    private java.lang.String phone;
	/**头像*/
	@Excel(name = "头像", width = 15)
    @ApiModelProperty(value = "头像")
    private java.lang.String avatar;
	/**状态，0：正常，1：冻结*/
	@Excel(name = "状态，0：正常，1：冻结", width = 15)
    @ApiModelProperty(value = "状态，0：正常，1：冻结")
    @Dict(dicCode = "user_status")
    private java.lang.String status;
    /**用户id*/
    @ApiModelProperty(value = "用户id")
    private java.lang.String userId;
	/**首次设置状态，0：未完成设置，1：已完成设置*/
	@Excel(name = "首次设置状态，0：未完成设置，1：已完成设置", width = 15)
    @ApiModelProperty(value = "首次设置状态，0：未完成设置，1：已完成设置")
    private java.lang.String settingsStatus;
	/**账号冻结原因*/
	@Excel(name = "账号冻结原因", width = 15)
    @ApiModelProperty(value = "账号冻结原因")
    private java.lang.String accountLockReason;
	/**综合评分*/
	@Excel(name = "综合评分", width = 15)
    @ApiModelProperty(value = "综合评分")
    private java.lang.Double score;
    /**技能*/
	@Excel(name = "技能", width = 15)
    @ApiModelProperty(value = "技能")
    private String skill;
	/**好评率*/
	@Excel(name = "好评率", width = 15)
    @ApiModelProperty(value = "好评率")
    private java.lang.String goodLevelRate;
    /**是否接单*/
	@Excel(name = "是否接单", width = 15)
    @ApiModelProperty(value = "是否接单")
    @Dict(dicCode = "yn")
    private java.lang.String orderStatus;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**商户id*/
    @ApiModelProperty(value = "商户id")
    private java.lang.String supplierId;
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
