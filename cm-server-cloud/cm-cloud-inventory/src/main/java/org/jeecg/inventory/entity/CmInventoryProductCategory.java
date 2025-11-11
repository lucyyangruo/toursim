package org.jeecg.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 商品分类表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
@Data
@TableName("cm_inventory_product_category")
@ApiModel(value="cm_inventory_product_category对象", description="商品分类表")
public class CmInventoryProductCategory implements Serializable {
    private static final long serialVersionUID = 1L;

	/**产品分类id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "产品分类id")
    private String id;
	/**分类名称*/
	@Excel(name = "分类名称", width = 15)
    @ApiModelProperty(value = "分类名称")
    private String name;
	/**上级分类id*/
	@Excel(name = "上级分类id", width = 15)
    @ApiModelProperty(value = "上级分类id")
    private String parentId;
    /**上级分类id*/
    @Excel(name = "上级id", width = 15)
    @ApiModelProperty(value = "上级id")
    private String parentIds;
	/**分类图片id*/
	@Excel(name = "分类图片id", width = 15)
    @ApiModelProperty(value = "分类图片id")
    private String imageId;
	/**是否有子节点*/
	@Excel(name = "是否有子节点", width = 15)
    @ApiModelProperty(value = "是否有子节点")
    private String hasChild;
	/**排序方式(数字越小越靠前)*/
	@Excel(name = "排序方式(数字越小越靠前)", width = 15)
    @ApiModelProperty(value = "排序方式(数字越小越靠前)")
    private Integer sort;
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
    @ApiModelProperty(value = "shop:商品,restaurant:餐饮")
    private String type;
}
