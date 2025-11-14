package org.jeecg.exterior.params;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import org.jeecg.exterior.util.CmEncryptedStringDeserializer;

import javax.validation.constraints.NotNull;

/**
 * 银行账户信息
 */
@Data
public class CmBankAcctDetailParam {
    // 账户类型(0对私，1对公)
    private String acctAttr;
    //账号
    @NotNull(message = "账号不能为空")
    @JsonDeserialize(using = CmEncryptedStringDeserializer.class)
    private String acctNum;
    //银行预留手机，对私=0必填
    private String bankReservePhone;
    //银行代码，对公必填
    private String openBankNo;
    //开户行支行名称(账户类型=1-对公，则必填)
    private String openBankBranchName;
    //支付行号(账户类型=1-对公，则必填)
    private String payBankNumber;
    //开户行所在省
    @NotNull(message = "开户行所在省不能为空")
    private String openBankProvince;
    //开户行所在市
    @NotNull(message = "开户行所在市不能为空")
    private String openBankCity;

}
