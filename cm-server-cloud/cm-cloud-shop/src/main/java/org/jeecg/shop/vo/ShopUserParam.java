package org.jeecg.shop.vo;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ShopUserParam {
    //用户id
    private String userId;
    //用户可用余额
    private BigDecimal balance;
    //用户可用积分
    private String points;
    //用户余额充值方式
    private String balanceMode;
    //用户余额充值备注
    private String balanceRemark;
    //用户余额充值数额
    private BigDecimal money;
    //用户积分充值方式
    private String pointsMode;
    //用户积分充值备注
    private String pointsRemark;
    //用户积分充值数额
    private Integer value;
    //用户充值方式,0表示余额充值，1表示积分充值
    private Integer source;
}
