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
 * @Description: cm_live_serve_type
 * @Author: jeecg-boot
 * @Date:   2024-09-04
 * @Version: V1.0
 */
@Data
@TableName("cm_live_serve_type")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_serve_type对象", description="cm_live_serve_type")
public class CmLiveServeType implements Serializable {
    private static final long serialVersionUID = 1L;

	/**服务类型id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "服务类型id")
    private java.lang.String id;
	/**服务类型编码*/
	@Excel(name = "服务类型编码", width = 15)
    @ApiModelProperty(value = "服务类型编码")
    private java.lang.String code;
	/**服务类型名称*/
	@Excel(name = "服务类型名称", width = 15)
    @ApiModelProperty(value = "服务类型名称")
    private java.lang.String name;
	/**服务类型图标*/
	@Excel(name = "服务类型图标", width = 15)
    @ApiModelProperty(value = "服务类型图标")
    private java.lang.String serveTypeIcon;
	/**服务类型图片*/
	@Excel(name = "服务类型图片", width = 15)
    @ApiModelProperty(value = "服务类型图片")
    private java.lang.String img;
	/**排序字段*/
	@Excel(name = "排序字段", width = 15)
    @ApiModelProperty(value = "排序字段")
    private java.lang.Integer sortNum;
	/**是否启用，0草稿,1禁用，2启用*/
	@Excel(name = "是否启用，0草稿,1禁用，2启用", width = 15)
    @ApiModelProperty(value = "是否启用，0草稿,1禁用，2启用")
    @Dict(dicCode = "service_type_status")
    private java.lang.Integer activeStatus;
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
    private java.lang.String delFlag;
    private String type;
}
