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
 * @Description: cm_shop_product_sku
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_product_sku")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_product_sku对象", description="cm_shop_product_sku")
public class CmShopProductSku implements Serializable {
    private static final long serialVersionUID = 1L;

	/**产品规格id*/
	@Excel(name = "产品规格id", width = 15)
    @ApiModelProperty(value = "产品规格id")
    private String id;
	/**产品id*/
	@Excel(name = "产品id", width = 15)
    @ApiModelProperty(value = "产品id")
    private String productId;
	/**产品sku记录索引 (由规格id组成)*/
	@Excel(name = "产品sku记录索引 (由规格id组成)", width = 15)
    @ApiModelProperty(value = "产品sku记录索引 (由规格id组成)")
    private String specSkuId;
	/**规格图片id*/
	@Excel(name = "规格图片id", width = 15)
    @ApiModelProperty(value = "规格图片id")
    private String imageId;
	/**产品编码*/
	@Excel(name = "产品编码", width = 15)
    @ApiModelProperty(value = "产品编码")
    private String productNo;
	/**产品价格*/
	@Excel(name = "产品价格", width = 15)
    @ApiModelProperty(value = "产品价格")
    private BigDecimal productPrice;
	/**产品划线价*/
	@Excel(name = "产品划线价", width = 15)
    @ApiModelProperty(value = "产品划线价")
    private BigDecimal linePrice;
	/**产品底价*/
	@Excel(name = "产品底价", width = 15)
    @ApiModelProperty(value = "产品底价")
    private BigDecimal lowPrice;
	/**当前库存数量*/
	@Excel(name = "当前库存数量", width = 15)
    @ApiModelProperty(value = "当前库存数量")
    private Integer stockNum;
	/**产品销量(废弃)*/
	@Excel(name = "产品销量(废弃)", width = 15)
    @ApiModelProperty(value = "产品销量(废弃)")
    private Integer productSales;
	/**产品重量(Kg)*/
	@Excel(name = "产品重量(Kg)", width = 15)
    @ApiModelProperty(value = "产品重量(Kg)")
    private Double productWeight;
	/**供应商价格*/
	@Excel(name = "供应商价格", width = 15)
    @ApiModelProperty(value = "供应商价格")
    private BigDecimal supplierPrice;
	/**应用id*/
	@Excel(name = "应用id", width = 15)
    @ApiModelProperty(value = "应用id")
    private Integer appId;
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
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private String tenantId;
}
