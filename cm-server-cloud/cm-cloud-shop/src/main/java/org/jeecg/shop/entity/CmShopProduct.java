package org.jeecg.shop.entity;

import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 商品记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_product")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_product对象", description="商品记录表")
public class CmShopProduct implements Serializable {
    private static final long serialVersionUID = 1L;

	/**产品id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "产品id")
    private String id;
	/**产品名称*/
	@Excel(name = "产品名称", width = 15)
    @ApiModelProperty(value = "产品名称")
    private String productName;
	/**产品一口价*/
	@Excel(name = "产品一口价", width = 15)
    @ApiModelProperty(value = "产品一口价")
    private BigDecimal productPrice;
	/**产品划线价*/
	@Excel(name = "产品划线价", width = 15)
    @ApiModelProperty(value = "产品划线价")
    private BigDecimal linePrice;
	/**多规格最高价*/
	@Excel(name = "多规格最高价", width = 15)
    @ApiModelProperty(value = "多规格最高价")
    private BigDecimal highPrice;
	/**产品编码*/
	@Excel(name = "产品编码", width = 15)
    @ApiModelProperty(value = "产品编码")
    private String productNo;
	/**产品总库存*/
	@Excel(name = "产品总库存", width = 15)
    @ApiModelProperty(value = "产品总库存")
    private Integer productStock;
	/**视频id*/
	@Excel(name = "视频id", width = 15)
    @ApiModelProperty(value = "视频id")
    private String videoId;
	/**视频封面id*/
	@Excel(name = "视频封面id", width = 15)
    @ApiModelProperty(value = "视频封面id")
    private String posterId;
	/**商品卖点*/
	@Excel(name = "商品卖点", width = 15)
    @ApiModelProperty(value = "商品卖点")
    private String sellingPoint;
	/**产品分类id*/
	@Excel(name = "产品分类id", width = 15)
    @ApiModelProperty(value = "产品分类id")
    private String categoryId;
	/**产品规格(10单规格 20多规格)*/
	@Excel(name = "产品规格(10单规格 20多规格)", width = 15)
    @ApiModelProperty(value = "产品规格(10单规格 20多规格)")
    private String specType;
	/**库存计算方式(10下单减库存 20付款减库存)*/
	@Excel(name = "库存计算方式(10下单减库存 20付款减库存)", width = 15)
    @ApiModelProperty(value = "库存计算方式(10下单减库存 20付款减库存)")
    private String deductStockType;
	/**产品详情*/
	@Excel(name = "产品详情", width = 15)
    @ApiModelProperty(value = "产品详情")
    private String content;
	/**初始销量*/
	@Excel(name = "初始销量", width = 15)
    @ApiModelProperty(value = "初始销量")
    private Integer salesInitial;
	/**实际销量*/
	@Excel(name = "实际销量", width = 15)
    @ApiModelProperty(value = "实际销量")
    private Integer salesActual;
	/**产品排序(数字越小越靠前)*/
	@Excel(name = "产品排序(数字越小越靠前)", width = 15)
    @ApiModelProperty(value = "产品排序(数字越小越靠前)")
    private Integer productSort;
	/**配送模板id*/
	@Excel(name = "配送模板id", width = 15)
    @ApiModelProperty(value = "配送模板id")
    private Integer deliveryId;
	/**是否开启积分赠送(1开启 0关闭)*/
	@Excel(name = "是否开启积分赠送(1开启 0关闭)", width = 15)
    @ApiModelProperty(value = "是否开启积分赠送(1开启 0关闭)")
    private String isPointsGift;
	/**是否允许使用积分抵扣(1允许 0不允许)*/
	@Excel(name = "是否允许使用积分抵扣(1允许 0不允许)", width = 15)
    @ApiModelProperty(value = "是否允许使用积分抵扣(1允许 0不允许)")
    private String isPointsDiscount;
	/**最大积分抵扣数量*/
	@Excel(name = "最大积分抵扣数量", width = 15)
    @ApiModelProperty(value = "最大积分抵扣数量")
    private Integer maxPointsDiscount;
	/**是否开启会员折扣(1开启 0关闭)*/
	@Excel(name = "是否开启会员折扣(1开启 0关闭)", width = 15)
    @ApiModelProperty(value = "是否开启会员折扣(1开启 0关闭)")
    private String isEnableGrade;
	/**会员折扣设置(0默认等级折扣 1单独设置折扣)*/
	@Excel(name = "会员折扣设置(0默认等级折扣 1单独设置折扣)", width = 15)
    @ApiModelProperty(value = "会员折扣设置(0默认等级折扣 1单独设置折扣)")
    private String isAloneGrade;
	/**单独设置折扣的配置*/
	@Excel(name = "单独设置折扣的配置", width = 15)
    @ApiModelProperty(value = "单独设置折扣的配置")
    private String aloneGradeEquity;
	/**折扣金额类型(10百分比 20固定金额)*/
	@Excel(name = "折扣金额类型(10百分比 20固定金额)", width = 15)
    @ApiModelProperty(value = "折扣金额类型(10百分比 20固定金额)")
    private Integer aloneGradeType;
	/**产品状态(10销售中 20仓库中 30回收站)*/
	@Excel(name = "产品状态(10销售中 20仓库中 30回收站)", width = 15)
    @ApiModelProperty(value = "产品状态(10销售中 20仓库中 30回收站)")
    private String productStatus;
	/**审核状态0待审核1审核通过2审核未通过3强制下架4草稿*/
	@Excel(name = "审核状态0待审核1审核通过2审核未通过3强制下架4草稿", width = 15)
    @ApiModelProperty(value = "审核状态0待审核1审核通过2审核未通过3强制下架4草稿")
    private String auditStatus;
	/**审核备注*/
	@Excel(name = "审核备注", width = 15)
    @ApiModelProperty(value = "审核备注")
    private String auditRemark;
	/**访问次数*/
	@Excel(name = "访问次数", width = 15)
    @ApiModelProperty(value = "访问次数")
    private Integer viewTimes;
	/**供应商id*/
	@Excel(name = "供应商id", width = 15)
    @ApiModelProperty(value = "供应商id")
    private String supplierId;
	/**供应商价格*/
	@Excel(name = "供应商价格", width = 15)
    @ApiModelProperty(value = "供应商价格")
    private BigDecimal supplierPrice;
	/**限购数量0为不限*/
	@Excel(name = "限购数量0为不限", width = 15)
    @ApiModelProperty(value = "限购数量0为不限")
    private Integer limitNum;
	/**可购买会员等级id，逗号隔开*/
	@Excel(name = "可购买会员等级id，逗号隔开", width = 15)
    @ApiModelProperty(value = "可购买会员等级id，逗号隔开")
    private String gradeIds;
	/**是否自动发货1自动0手动*/
	@Excel(name = "是否自动发货1自动0手动", width = 15)
    @ApiModelProperty(value = "是否自动发货1自动0手动")
    private String virtualAuto;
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
    private String delFlag;
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private String tenantId;
    @TableField(exist = false)
    private CmShopProductSku shopSku;
    @TableField(exist = false)
    private String categoryStr;
    @TableField(exist = false)
    private CmShopProductImage shopImage;
    private String isVirtual;
    @TableField(exist = false)
    private String approvalFlag;
    @TableField(exist = false)
    private String permissionSql;
    @TableField(exist = false)
    private String productId;
    @TableField(exist = false)
    private String categoryFlag;
    private String productHot;
    private String productSpecialOffer;
    @TableField(exist = false)
    private CmShopSupplier supplierInfo;
    @TableField(exist = false)
    @ApiModelProperty(value = "小程序供应商商品列表类型（xsz：销售中 kcyj：库存预警 ysw：已售完 yxj：已下架）")
    private String supplierProductType;
    @ApiModelProperty("路由")
    @TableField(exist = false)
    private String pagePath;
}
