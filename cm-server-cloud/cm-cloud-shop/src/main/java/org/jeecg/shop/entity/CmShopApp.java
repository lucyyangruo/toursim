package org.jeecg.shop.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: cm_shop_app
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_app")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_app对象", description="cm_shop_app")
public class CmShopApp implements Serializable {
    private static final long serialVersionUID = 1L;

	/**小程序id*/
	@Excel(name = "小程序id", width = 15)
    @ApiModelProperty(value = "小程序id")
    @TableId(type = IdType.ASSIGN_ID)
    private java.lang.String Id;
	/**应用名称*/
	@Excel(name = "应用名称", width = 15)
    @ApiModelProperty(value = "应用名称")
    private java.lang.String appName;
	/**logo*/
	@Excel(name = "logo", width = 15)
    @ApiModelProperty(value = "logo")
    private java.lang.Integer logo;
	/**通行证是否开发0,不开放1,开放*/
	@Excel(name = "通行证是否开发0,不开放1,开放", width = 15)
    @ApiModelProperty(value = "通行证是否开发0,不开放1,开放")
    private java.lang.Integer passportOpen;
	/**通行证类型10,微信开放平台,20手机号30,账号密码*/
	@Excel(name = "通行证类型10,微信开放平台,20手机号30,账号密码", width = 15)
    @ApiModelProperty(value = "通行证类型10,微信开放平台,20手机号30,账号密码")
    private java.lang.Integer passportType;
	/**是否回收*/
	@Excel(name = "是否回收", width = 15)
    @ApiModelProperty(value = "是否回收")
    private java.lang.Integer isRecycle;
	/**过期时间*/
	@Excel(name = "过期时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "过期时间")
    private java.util.Date expireTime;
	/**支付类型，json格式*/
	@Excel(name = "支付类型，json格式", width = 15)
    @ApiModelProperty(value = "支付类型，json格式")
    private java.lang.String payType;
    @TableField(exist = false)
    private java.lang.String wxPayType;
    @TableField(exist = false)
    private java.lang.String h5PayType;
	/**微信支付方式v2：2,v3：3*/
	@Excel(name = "微信支付方式v2：2,v3：3", width = 15)
    @ApiModelProperty(value = "微信支付方式v2：2,v3：3")
    private java.lang.Integer wxPayKind;
	/**微信商户号id*/
	@Excel(name = "微信商户号id", width = 15)
    @ApiModelProperty(value = "微信商户号id")
    private java.lang.String mchid;
	/**微信支付密钥*/
	@Excel(name = "微信支付密钥", width = 15)
    @ApiModelProperty(value = "微信支付密钥")
    private java.lang.String apikey;
	/**p12*/
	@Excel(name = "p12", width = 15)
    private transient java.lang.String p12String;

    private byte[] p12;

    public byte[] getP12(){
        if(p12String==null){
            return null;
        }
        try {
            return p12String.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getP12String(){
        if(p12==null || p12.length==0){
            return "";
        }
        try {
            return new String(p12,"UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return "";
    }
	/**证书文件cert*/
	@Excel(name = "证书文件cert", width = 15)
    @ApiModelProperty(value = "证书文件cert")
    private java.lang.String certPem;
	/**证书文件key*/
	@Excel(name = "证书文件key", width = 15)
    @ApiModelProperty(value = "证书文件key")
    private java.lang.String keyPem;
	/**微信平台证书序列号*/
	@Excel(name = "微信平台证书序列号", width = 15)
    @ApiModelProperty(value = "微信平台证书序列号")
    private java.lang.String wechatpaySerial;
	/**支付宝商户号*/
	@Excel(name = "支付宝商户号", width = 15)
    @ApiModelProperty(value = "支付宝商户号")
    private java.lang.String alipayAppid;
	/**支付宝公钥*/
	@Excel(name = "支付宝公钥", width = 15)
    @ApiModelProperty(value = "支付宝公钥")
    private java.lang.String alipayPublickey;
	/**应用私钥*/
	@Excel(name = "应用私钥", width = 15)
    @ApiModelProperty(value = "应用私钥")
    private java.lang.String alipayPrivatekey;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private java.lang.String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
	/**0表示未删除,1表示删除*/
	@Excel(name = "0表示未删除,1表示删除", width = 15)
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private java.lang.Integer delFlag;
	/**租户id*/
	@Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private java.lang.String tenantId;
}
