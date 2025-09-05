package org.jeecg.shop.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 提现设置参数对象
 */
@Data
@ApiModel(value="提现设置参数对象", description="提现设置参数对象")
public class CmShopSupplierAccountParam{
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "支付宝姓名")
    @NotBlank(message = "支付宝姓名不能为空")
    private String alipayName;
    @ApiModelProperty(value = "支付宝账号")
    @NotBlank(message = "支付宝账号不能为空")
    private String alipayAccount;
    @ApiModelProperty(value = "开户行名称")
    @NotBlank(message = "开户行名称不能为空")
    private String bankName;
    @ApiModelProperty(value = "银行开户名")
    @NotBlank(message = "银行开户名不能为空")
    private String bankAccount;
    @ApiModelProperty(value = "银行卡号")
    @NotBlank(message = "银行卡号不能为空")
    private String bankCard;
}
