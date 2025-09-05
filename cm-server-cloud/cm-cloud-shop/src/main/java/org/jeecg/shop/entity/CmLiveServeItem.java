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
 * @Description: cm_live_serve_item
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
@Data
@TableName("cm_live_serve_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_serve_item对象", description="cm_live_serve_item")
public class CmLiveServeItem implements Serializable {
    private static final long serialVersionUID = 1L;

	/**服务项id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "服务项id")
    private java.lang.String id;
	/**服务编码*/
	@Excel(name = "服务编码", width = 15)
    @ApiModelProperty(value = "服务编码")
    private java.lang.String code;
	/**服务类型id*/
	@Excel(name = "服务类型id", width = 15)
    @ApiModelProperty(value = "服务类型id")
    @Dict(dictTable = "cm_live_serve_type", dicText = "name", dicCode = "id",ds = "slave")
    private java.lang.String serveTypeId;
	/**服务名称*/
	@Excel(name = "服务名称", width = 15)
    @ApiModelProperty(value = "服务名称")
    private java.lang.String name;
	/**服务图标*/
	@Excel(name = "服务图标", width = 15)
    @ApiModelProperty(value = "服务图标")
    private java.lang.String serveItemIcon;
	/**服务图片*/
	@Excel(name = "服务图片", width = 15)
    @ApiModelProperty(value = "服务图片")
    private java.lang.String img;
	/**服务数量单位*/
	@Excel(name = "服务数量单位", width = 15)
    @ApiModelProperty(value = "服务数量单位")
    private java.lang.Integer unit;
	/**服务描述*/
	@Excel(name = "服务描述", width = 15)
    @ApiModelProperty(value = "服务描述")
    private java.lang.String description;
	/**服务详图*/
	@Excel(name = "服务详图", width = 15)
    @ApiModelProperty(value = "服务详图")
    private java.lang.String detailImg;
	/**参考价格*/
	@Excel(name = "参考价格", width = 15)
    @ApiModelProperty(value = "参考价格")
    private java.math.BigDecimal referencePrice;
	/**排序字段*/
	@Excel(name = "排序字段", width = 15)
    @ApiModelProperty(value = "排序字段")
    private java.lang.Integer sortNum;
	/**活动状态，0：草稿，1禁用，2启用*/
	@Excel(name = "活动状态，0：草稿，1禁用，2启用", width = 15)
    @ApiModelProperty(value = "服务状态，0：草稿，1禁用，2启用")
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
    /**商户id*/
    @ApiModelProperty(value = "商户id")
    private java.lang.String supplierId;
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
    private String serviceLabel;
}
