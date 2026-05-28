package org.jeecg.b2b.collective.entity;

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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_b2b_collective_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "集采单", description = "集采单主表")
public class CmB2bCollectiveOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "集采单编号（CL+日期+序号）")
    private String collectiveNo;

    @ApiModelProperty(value = "目标供应商ID")
    private String supplierId;

    @ApiModelProperty(value = "集采单状态 0=待供应商接单 1=已接单 2=发货中 3=已完成 4=取消 5=异常 6=超时")
    private Integer orderStatus;

    @ApiModelProperty(value = "集采总金额（按供应商报价）")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "聚合门店订单数")
    private Integer orderCount;

    @ApiModelProperty(value = "触发方式：QTY_THRESHOLD/TIME_THRESHOLD/MANUAL")
    private String triggerType;

    @ApiModelProperty(value = "平台备注")
    private String remark;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "供应商接单时间")
    private Date confirmTime;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计发货日期")
    private Date expectedDeliveryDate;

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

    @TableLogic
    @ApiModelProperty(value = "删除标志 0=正常 1=删除")
    private Integer delFlag;
}
