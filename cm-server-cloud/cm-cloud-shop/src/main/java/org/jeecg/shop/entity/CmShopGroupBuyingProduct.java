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
 * @Description: 团购商品记录
 * @Author: jeecg-boot
 * @Date:   2025-04-18
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_group_buying_product")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_group_buying_product对象", description="团购商品记录")
public class CmShopGroupBuyingProduct implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
	/**商户id*/
	@Excel(name = "商户id", width = 15)
    @ApiModelProperty(value = "商户id")
    private String supplierId;
	/**商品id*/
	@Excel(name = "商品id", width = 15)
    @ApiModelProperty(value = "商品id")
    private String productId;
	/**拼单时限*/
	@Excel(name = "拼单时限（分钟）", width = 15)
    @ApiModelProperty(value = "拼单时限（分钟）")
    private Integer orderDeadline;
	/**库存*/
	@Excel(name = "库存", width = 15)
    @ApiModelProperty(value = "库存")
    private Integer groupBuyingNum;
    /**是否限购*/
    @Excel(name = "是否限购", width = 15)
    @ApiModelProperty(value = "是否限购")
    private Integer isLimit;
    /**限购数量*/
    @Excel(name = "限购数量", width = 15)
    @ApiModelProperty(value = "限购数量")
    private Integer quota;
    /**修改时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "拼单开始时间")
    private Date startTime;
    /**修改时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "拼单结束时间")
    private Date endTime;
	/**单个商品价格（元）*/
	@Excel(name = "单个商品价格（元）", width = 15)
    @ApiModelProperty(value = "单个商品价格（元）")
    private BigDecimal unitPrice;
	/**拼团所需人数*/
	@Excel(name = "拼团所需人数", width = 15)
    @ApiModelProperty(value = "拼团所需人数")
    private Integer groupBuyingPersonNum;
	/**商品类型（1：普通商品，2：旅游商品）*/
	@Excel(name = "商品类型（1：普通商品，2：旅游商品）", width = 15)
    @ApiModelProperty(value = "商品类型（1：普通商品，2：旅游商品）")
    @Dict(dicCode = "group_product_type")
    private String productType;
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
}
