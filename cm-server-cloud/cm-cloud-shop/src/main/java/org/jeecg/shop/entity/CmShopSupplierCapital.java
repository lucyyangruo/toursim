package org.jeecg.shop.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 供应商资金明细表
 */
@Data
@TableName("cm_shop_supplier_capital")
public class CmShopSupplierCapital {
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.ASSIGN_ID)
    private java.lang.String id;
    //商户id
    private String supplierId;
    //资金流动类型 (10订单收入 20提现支出)
    private String flowType;
    //金额
    private BigDecimal money;
    //描述
    private String description;
    //小程序id
    private Integer appId;
    //创建人
    private String createBy;
    //修改人
    private String updateBy;
    //租户id
    private String tenantId;
    //修改时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    //创建时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private Integer delFlag;
}
