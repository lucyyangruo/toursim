package org.jeecg.shop.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_shop_order_settled")
public class CmShopOrderSettled {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String orderId;
    //供应商id
    private String supplierId;
    //订单金额，不包括运费
    private BigDecimal orderMoney;
    //支付金额
    private BigDecimal payMoney;
    //运费
    private BigDecimal expressMoney;
    //店铺金额
    private BigDecimal supplierMoney;
    //供应商实际结算金额
    private BigDecimal realSupplierMoney;
    //平台抽成
    private BigDecimal sysMoney;
    //平台实际结算金额
    private BigDecimal realSysMoney;
    //分销佣金
    private BigDecimal agentMoney;
    //退款金额
    private BigDecimal refundMoney;
    //供应商退款金额
    private BigDecimal refundSupplierMoney;
    //平台退款结算金额
    private BigDecimal refundSysMoney;
    private String createBy;
    private String updateBy;
    private String tenantId;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @TableLogic
    private Integer delFlag;
    @TableField(exist = false)
    private String settledTime;
    @TableField(exist = false)
    private String permissionSql;
    @TableField(exist = false)
    private String orderNo;

}
