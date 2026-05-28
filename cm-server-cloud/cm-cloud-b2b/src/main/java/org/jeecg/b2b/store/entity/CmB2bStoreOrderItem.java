package org.jeecg.b2b.store.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_b2b_store_order_item")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "门店订单明细", description = "含价格快照，集采后回填collective_item_id")
public class CmB2bStoreOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "所属订单ID")
    private String storeOrderId;

    @ApiModelProperty(value = "平台目录商品ID")
    private String catalogId;

    @ApiModelProperty(value = "商品名称快照")
    private String productName;

    @ApiModelProperty(value = "规格快照")
    private String spec;

    @ApiModelProperty(value = "单位快照")
    private String unit;

    @ApiModelProperty(value = "下单数量")
    private Integer quantity;

    @ApiModelProperty(value = "刊价快照（下单时目录基础价）")
    private BigDecimal catalogPrice;

    @ApiModelProperty(value = "实际成交价快照（阶梯价计算后）")
    private BigDecimal actualPrice;

    @ApiModelProperty(value = "小计 = actualPrice × quantity")
    private BigDecimal subtotal;

    @ApiModelProperty(value = "集采明细ID（下单时为空，集采单生成后回填）")
    private String collectiveItemId;

    @ApiModelProperty(value = "已收货数量")
    private Integer receivedQty;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "修改人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
}
