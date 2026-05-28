package org.jeecg.b2b.store.entity;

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
@TableName("cm_b2b_store_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "门店采购单", description = "门店提交后即生成，付款前可取消")
public class CmB2bStoreOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "订单编号（B2B+日期+序号）")
    private String orderNo;

    @ApiModelProperty(value = "门店ID")
    private String storeId;

    @ApiModelProperty(value = "订单状态 0=待支付 1=已支付待集采 2=集采中 3=发货中 4=部分收货 5=已完成 6=已取消 7=退款中 8=已退款")
    private Integer orderStatus;

    @ApiModelProperty(value = "订单总金额（按平台目录价）")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "实际支付金额")
    private BigDecimal paidAmount;

    @ApiModelProperty(value = "支付记录ID")
    private String paymentId;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "支付确认时间")
    private Date paymentTime;

    @ApiModelProperty(value = "支付方式：WECHAT/ALIPAY/TONGLIAN/OFFLINE")
    private String paymentMethod;

    @ApiModelProperty(value = "收货地址（JSON快照）")
    private String deliveryAddress;

    @ApiModelProperty(value = "门店备注")
    private String remark;

    @ApiModelProperty(value = "取消原因")
    private String cancelReason;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "取消时间")
    private Date cancelTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "待支付超时时间（默认下单后24h）")
    private Date expiredTime;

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
