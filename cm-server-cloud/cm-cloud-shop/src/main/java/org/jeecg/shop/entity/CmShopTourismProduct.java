package org.jeecg.shop.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 旅游产品表
 * @Author: jeecg-boot
 * @Date:   2024-11-04
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_tourism_product")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CmShopTourismProduct implements Serializable {
    private static final long serialVersionUID = 1L;
	@TableId(type = IdType.ASSIGN_ID)
    private String id;
    //产品名称
    @ApiModelProperty(value = "产品名称")
    private String productName;
    //产品价格
    @ApiModelProperty(value = "产品价格")
    private BigDecimal ticketPrice;
    //产品划线价
    @ApiModelProperty(value = "产品划线价")
    private BigDecimal linePrice;
    //产品分类
    @ApiModelProperty(value = "产品分类")
    private String productCategory;
    //预约日期范围
    @ApiModelProperty(value = "预约日期范围")
    private String reservationTime;
    //库存计算方式(10:预约减库存 20:付款减库存)
    @Dict(dicCode = "cm_shop_stock_type")
    @ApiModelProperty(value = "库存计算方式(10:预约减库存 20:付款减库存)")
    private String deductStockType;
    //是否开启会员折扣(0：关闭 1：开启)
    @ApiModelProperty(value = "是否开启会员折扣(0：关闭 1：开启)")
    private String isEnableGrade;
    //库存
    @ApiModelProperty(value = "库存")
    private Integer ticketStock;
    //限购数量 0为不限
    @ApiModelProperty(value = "限购数量 0为不限")
    private Integer limitNum;
    //产品图片
    @ApiModelProperty(value = "产品图片")
    private String productPicture;
    //产品特色
    @ApiModelProperty(value = "产品特色")
    private String content;
    //攻略
    @ApiModelProperty(value = "攻略")
    private String strategyGuide;
    //初始销量
    @ApiModelProperty(value = "初始销量")
    private Integer salesInitial;
    //实际销量
    @ApiModelProperty(value = "实际销量")
    private Integer salesActual;
    //排序
    @ApiModelProperty(value = "排序")
    private String productSort;
    //访问次数
    @ApiModelProperty(value = "访问次数")
    private Integer viewTimes;
    //审核状态（0:待审核 1:审核通过 2:审核未通过）
    @Dict(dicCode = "audit_status")
    @ApiModelProperty(value = "审核状态（0:待审核 1:审核通过 2:审核未通过）")
    private java.lang.String auditStatus;
    //审核备注
    @ApiModelProperty(value = "审核备注")
    private java.lang.String auditRemark;
    //供应商id
    private java.lang.String supplierId;
	//创建人
    private java.lang.String createBy;
	//创建时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private java.util.Date createTime;
	//修改人
    private java.lang.String updateBy;
	//修改时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private java.util.Date updateTime;
	//删除标识
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private java.lang.String delFlag;
	//租户id
    private java.lang.String tenantId;
    @TableField(exist = false)
    private List<String> reservationTimeList;
    @TableField(exist = false)
    private CmShopSupplier supplierInfo;
}
