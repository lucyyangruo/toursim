package org.jeecg.exterior.entity;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 银行账户信息
 */
@Data
public class CmBankAcctDetail {
    @Excel(name = "支行行号")
    private String payBankNumber;
    @Excel(name = "开户行支行名称")
    private String openBankBranchName;
    @Excel(name = "开户行所在省")
    private String openBankProvince;
    @Excel(name = "开户行所在市")
    private String openBankCity;
    @Excel(name = "云商通银行代码")
    private String openBankNo;
}
