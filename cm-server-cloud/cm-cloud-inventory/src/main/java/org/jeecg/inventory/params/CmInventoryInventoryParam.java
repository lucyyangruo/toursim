package org.jeecg.inventory.params;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 库存
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_inventory_inventory_param对象", description="库存")
public class CmInventoryInventoryParam implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
    @ApiModelProperty(value = "id")
    private String id;
	/**商品ID*/
    @ApiModelProperty(value = "商品ID")
    private String productId;
    /**商品名称*/
    @ApiModelProperty(value = "商品名称")
    private String productName;
	/**仓库id*/
    @ApiModelProperty(value = "仓库id")
    private String warehouseId;
    /**仓库名称*/
    @ApiModelProperty(value = "仓库名称")
    private String warehouseName;
	/**结存数量*/
    @ApiModelProperty(value = "结存数量")
    private Integer quantity;
	/**库位*/
    @ApiModelProperty(value = "库位")
    private String location;
	/**备注*/
    @ApiModelProperty(value = "备注")
    private String remark;
	/**创建人ID*/
    @ApiModelProperty(value = "创建人ID")
    private String createId;
	/**创建时间*/
    @ApiModelProperty(value = "创建时间")
    private String createTime;
	/**修改人ID*/
    @ApiModelProperty(value = "修改人ID")
    private String updateId;
	/**修改时间*/
    @ApiModelProperty(value = "修改时间")
    private String updateTime;
	/**0表示未删除,1表示删除*/
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    private Integer delFlag;
    /**订单编码*/
    @ApiModelProperty(value = "订单编码")
    private Integer orderCode;
    /**订单名称*/
    @ApiModelProperty(value = "订单名称")
    private Integer orderName;
}
