package org.jeecg.shop.params;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/04/28/10:37
 * @Description:
 */

@Data
public class CmOrderParam {

    // 拼单商品id
    private String id;

    // numberId
    private String memberId;

    // 购买数量
    private Integer num;

    // 优惠卷id
    private String couponId;

    // 价格
    private Integer price;

    // 订单id
    private String orderId;

    // 账户令牌
    private String accountSecret;

    // token
    private String token;

    // openId
    private String openId;

    // 商品名称
    private String goodsName;

}
