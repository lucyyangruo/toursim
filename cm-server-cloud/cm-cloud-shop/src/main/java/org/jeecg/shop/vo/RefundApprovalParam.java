package org.jeecg.shop.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RefundApprovalParam {
    //售后单Id
    private String orderRefundId;
    //拒绝原因
    private String refuseDesc;
    //退款金额
    private BigDecimal refundMoney;
    //供应商id
    private String supplierId;
    //审核状态
    private String isAgree;
    //售后单换货物流Id
    private String sendExpressId;
    //售后单换货物流编号
    private String sendExpressNo;
}
