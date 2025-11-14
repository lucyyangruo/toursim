package org.jeecg.inventory.params;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_product_archive对象", description="商品档案param")
public class CmInventoryProductArchiveParam implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
    @ApiModelProperty(value = "id")
    private String id;
	/**商品名称*/
    @ApiModelProperty(value = "商品名称")
    private String productName;
	/**商品分类*/
    @ApiModelProperty(value = "商品分类")
    private String categoryId;
	/**商品规格*/
    @ApiModelProperty(value = "商品规格")
    private String spec;
	/**商品型号*/
    @ApiModelProperty(value = "商品型号")
    private String model;
	/**商品品牌*/
    @ApiModelProperty(value = "商品品牌")
    private String brand;
	/**计量单位*/
    @ApiModelProperty(value = "计量单位")
    private String unit;
	/**商品条码*/
    @ApiModelProperty(value = "商品条码")
    private String barcode;
	/**备注*/
    @ApiModelProperty(value = "备注")
    private String remark;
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
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    private Integer delFlag;
    /**商品分类*/
    @ApiModelProperty(value = "商品分类")
    private String categoryName;
}
