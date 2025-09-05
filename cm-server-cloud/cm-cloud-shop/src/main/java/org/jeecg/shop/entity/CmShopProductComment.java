package org.jeecg.shop.entity;

import java.io.Serializable;
import java.util.List;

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
 * @Description: cm_shop_product_comment
 * @Author: jeecg-boot
 * @Date:   2024-08-29
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_product_comment")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_product_comment对象", description="cm_shop_product_comment")
public class CmShopProductComment implements Serializable {
    private static final long serialVersionUID = 1L;

	/**评价id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "评价id")
    private java.lang.String id;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String supplierId;
	/**评分 (10好评 20中评 30差评)*/
	@Excel(name = "评分 (10好评 20中评 30差评)", width = 15)
    @ApiModelProperty(value = "评分 (10好评 20中评 30差评)")
    @Dict(dicCode = "score_type")
    private java.lang.String score;
	/**描述评分*/
	@Excel(name = "描述评分", width = 15)
    @ApiModelProperty(value = "描述评分")
    private java.lang.String describeScore;
	/**物流服务评分总分5分*/
	@Excel(name = "物流服务评分总分5分", width = 15)
    @ApiModelProperty(value = "物流服务评分总分5分")
    private java.lang.Integer expressScore;
	/**服务态度评分总分5分*/
	@Excel(name = "服务态度评分总分5分", width = 15)
    @ApiModelProperty(value = "服务态度评分总分5分")
    private java.lang.Integer serverScore;
	/**评价内容*/
	@Excel(name = "评价内容", width = 15)
    @ApiModelProperty(value = "评价内容")
    private java.lang.String content;
	/**是否为图片评价*/
	@Excel(name = "是否为图片评价", width = 15)
    @ApiModelProperty(value = "是否为图片评价")
    private java.lang.Integer isPicture;
	/**评价排序*/
	@Excel(name = "评价排序", width = 15)
    @ApiModelProperty(value = "评价排序")
    private java.lang.Integer sort;
	/**评价状态(0=待审核 1=审核通过2=审核不通过)*/
	@Excel(name = "评价状态(0=待审核 1=审核通过2=审核不通过)", width = 15)
    @ApiModelProperty(value = "评价状态(0=待审核 1=审核通过2=审核不通过)")
    @Dict(dicCode = "comment_status")
    private java.lang.String status;
	/**用户id*/
	@Excel(name = "用户id", width = 15)
    @ApiModelProperty(value = "用户id")
    private java.lang.String userId;
	/**订单id*/
	@Excel(name = "订单id", width = 15)
    @ApiModelProperty(value = "订单id")
    private java.lang.String orderId;
	/**商品id*/
	@Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    private java.lang.String productId;
	/**订单商品id*/
	@Excel(name = "订单商品id", width = 15)
    @ApiModelProperty(value = "订单商品id")
    private java.lang.String orderProductId;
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
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private java.lang.String tenantId;
    @TableField(exist = false)
    private CmShopProduct shopProduct;
    @ApiModelProperty("评论图片")
    private String picture;
    @TableField(exist = false)
    private String nickName;
    @TableField(exist = false)
    private List<CmShopProduct> shopProductList;
}
