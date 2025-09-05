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
 * @Description: 商家门店信息
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
@Data
@TableName("cm_live_store")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_live_store对象", description="商家门店信息")
public class CmLiveStore implements Serializable {
    private static final long serialVersionUID = 1L;

	/**门店id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "门店id")
    private java.lang.String id;
	/**门店名称*/
	@Excel(name = "门店名称", width = 15)
    @ApiModelProperty(value = "门店名称")
    private java.lang.String storeName;
	/**门店logo图片*/
	@Excel(name = "门店logo图片", width = 15)
    @ApiModelProperty(value = "门店logo图片")
    private java.lang.String logoImageUrl;
	/**联系人*/
	@Excel(name = "负责人", width = 15)
    @ApiModelProperty(value = "负责人")
    @Dict(dictTable = "cm_live_serve_provider", dicText = "name", dicCode = "id",ds = "slave")
    private java.lang.String linkman;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private java.lang.String phone;
	/**营业时间*/
	@Excel(name = "营业时间", width = 15)
    @ApiModelProperty(value = "营业时间")
    private java.lang.String shopHours;
	/**详细地址*/
	@Excel(name = "详细地址", width = 15)
    @ApiModelProperty(value = "详细地址")
    private java.lang.String address;
	/**门店坐标经度*/
	@Excel(name = "门店坐标经度", width = 15)
    @ApiModelProperty(value = "门店坐标经度")
    private java.lang.String longitude;
	/**门店坐标纬度*/
	@Excel(name = "门店坐标纬度", width = 15)
    @ApiModelProperty(value = "门店坐标纬度")
    private java.lang.String latitude;
	/**geohash*/
	@Excel(name = "geohash", width = 15)
    @ApiModelProperty(value = "geohash")
    private java.lang.String geohash;
	/**门店简介*/
	@Excel(name = "门店简介", width = 15)
    @ApiModelProperty(value = "门店简介")
    private java.lang.String summary;
	/**门店排序(数字越小越靠前)*/
	@Excel(name = "门店排序(数字越小越靠前)", width = 15)
    @ApiModelProperty(value = "门店排序(数字越小越靠前)")
    private java.lang.Integer sort;
	/**门店状态(0禁用 1启用)*/
	@Excel(name = "门店状态(0禁用 1启用)", width = 15, dicCode = "cm_qy_status")
	@Dict(dicCode = "cm_qy_status")
    @ApiModelProperty(value = "门店状态(0禁用 1启用)")
    private String status;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String shopSupplierId;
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
    @ApiModelProperty(value = "服务类型")
    private String serviceType;
    @ApiModelProperty(value = "服务标准")
    private String serviceStandard;
    @ApiModelProperty(value = "服务售后详情")
    private String serviceRefundDetails;
}
