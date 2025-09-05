package org.jeecg.shop.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * 拼团订单
 *
 * 新增订单--》支付--》
 *
 * 0发起中 / 1进行中 / 2拼单失败 / 3订单完成
 * 0 未支付 / 1 已支付 /
 *
 */

@Getter
@AllArgsConstructor
public enum GroupOrderEnum {

    // 订单状态
    INITIATING("发起中", "0"),
    INPROGRESS("进行中", "1"),
    // CANCELORDER("拼单取消", "2"),
    CANCELORDER("已关闭", "2"),
    COMPLETED("订单完成", "3"),
    // SPLICINGFAILED("拼单失败", "4"),

    // 子订单状态
    UNPAID("未支付", "1"),
    PAID("已支付", "2"),
    TIMEOUT("支付超时", "3"),
    TIMEOUTREFUNDED("拼单超时已退款", "6"),
    TIMEOUTNOTREFUNDED("拼单超时未退款", "5"),
    CANCEL("取消", "4"),
    // 订单兑换状态
    ALREADYREDEEMED("已兑换", "7"),
    NOTREDEEMED("未兑换", "8");

    private final String status;
    private final String code;

}
