

package org.jeecg.modules.system.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 微信小程序登录参数
 */
@Data
@Accessors(chain = true)
public class AppWxModel implements Serializable {
    private static final long serialVersionUID = -6837743695182542110L;

    @ApiModelProperty("invitationId")
    private Integer invitationId;

    @NotEmpty(message = "code不能为空")
    @ApiModelProperty("code")
    private String code;

    @NotEmpty(message = "encryptedData不能为空")
    @ApiModelProperty("加密信息")
    private String encryptedData;

    @NotEmpty(message = "iv不能为空")
    @ApiModelProperty("iv")
    private String iv;

    @NotEmpty(message = "signature不能为空")
    @ApiModelProperty("signature")
    private String signature;

    @ApiModelProperty("推荐人id")
    private String refereeId;

    @NotEmpty(message = "管理员账号不能为空")
    @ApiModelProperty("管理员账号")
    private String source;

    @ApiModelProperty("token")
    private String token;

    @NotEmpty(message = "appId不能为空")
    @ApiModelProperty("appId")
    private String appId;

    @NotEmpty(message = "用户信息不能为空")
    @ApiModelProperty("userInfo")
    private String userInfo;

    @ApiModelProperty(value = "登录类型（手机号：mobile 快捷登录 quick）")
    private String loginType;

    @ApiModelProperty(value = "手机号")
    private String mobile;

    @ApiModelProperty(value = "验证码")
    private String captcha;

    @ApiModelProperty(value = "openId")
    private String openId;
    @ApiModelProperty(value = "真实姓名")
    private String realName;
    @ApiModelProperty(value = "身份证")
    private String cert;
    @ApiModelProperty(value = "账号")
    private String username;
    @ApiModelProperty(value = "密码")
    private String password;

}
