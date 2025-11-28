package org.jeecg.exterior.params;

import lombok.Data;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 企业基本信息
 */
@Data
public class CmEnterpriseBaseInfoParam {
    //企业名称
    @NotNull(message = "企业名称不能为空")
    private String enterpriseName;
    //企业注册地址
    @NotNull(message = "企业注册地址不能为空")
    private String enterpriseAdress;
    //统一社会信用
    @NotNull(message = "统一社会信用不能为空")
    private String unifiedSocialCredit;
    //营业证件有效期
    private String busLicenseValidate;
    //法人姓名
    @NotNull(message = "法人姓名不能为空")
    private String legalPersonName;
    //法人证件类型
    @NotNull(message = "法人证件类型不能为空")
    private String legalPersonCerType;
    //法人证件号码
    @NotNull(message = "法人证件号码不能为空")
    private String legalPersonCerNum;
    //法人证件有效开始日期
    private String idValidateStart;
    //法人证件有效截止日期
    private String idValidateEnd;
    //法人手机号码
    @NotNull(message = "法人手机号码不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号码")
    private String legalPersonPhone;
    //省市地区码
    private String addressCode;
    //企业性质：1-企业 2-个体工商户 3-事业单位
    private String enterpriseNature;

}
