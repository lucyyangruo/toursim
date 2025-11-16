package org.jeecg.shop.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Data
@TableName("cm_shop_supplier")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_shop_supplier对象", description="商户基本信息")
public class CmShopSupplier implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键id")
    private java.lang.String id;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String name;
	/**真实姓名*/
	@Excel(name = "真实姓名", width = 15)
    @ApiModelProperty(value = "真实姓名")
    private java.lang.String realName;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private java.lang.String linkName;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private java.lang.String linkPhone;
	/**logo*/
	@Excel(name = "logo", width = 15)
    @ApiModelProperty(value = "logo")
    private java.lang.String logoId;
	/**联系地址*/
	@Excel(name = "联系地址", width = 15)
    @ApiModelProperty(value = "联系地址")
    private java.lang.String address;
	/**营业执照*/
	@Excel(name = "营业执照", width = 15)
    @ApiModelProperty(value = "营业执照")
    private java.lang.String businessId;
	/**商家介绍*/
	@Excel(name = "商家介绍", width = 15)
    @ApiModelProperty(value = "商家介绍")
    private java.lang.String description;
	/**在线客服开关0，不开启1，开启*/
	@Excel(name = "在线客服开关0，不开启1，开启", width = 15)
    @ApiModelProperty(value = "在线客服开关0，不开启1，开启")
    private java.lang.Integer openService;
	/**总货款*/
	@Excel(name = "总货款", width = 15)
    @ApiModelProperty(value = "总货款")
    private java.math.BigDecimal totalMoney;
	/**当前可提现金额*/
	@Excel(name = "当前可提现金额", width = 15)
    @ApiModelProperty(value = "当前可提现金额")
    private java.math.BigDecimal money;
	/**已冻结金额*/
	@Excel(name = "已冻结金额", width = 15)
    @ApiModelProperty(value = "已冻结金额")
    private java.math.BigDecimal freezeMoney;
	/**累积提现佣金*/
	@Excel(name = "累积提现佣金", width = 15)
    @ApiModelProperty(value = "累积提现佣金")
    private java.math.BigDecimal cashMoney;
	/**保证金*/
	@Excel(name = "保证金", width = 15)
    @ApiModelProperty(value = "保证金")
    private java.math.BigDecimal depositMoney;
	/**是否删除0，否1是*/
	@Excel(name = "是否删除0，否1是", width = 15)
    @ApiModelProperty(value = "是否删除0，否1是")
    @TableLogic
    private java.lang.Integer delFlag;
	/**会员id*/
	@Excel(name = "会员id", width = 15)
    @ApiModelProperty(value = "会员id")
    private java.lang.String userId;
	/**主营分类id*/
	@Excel(name = "主营分类id", width = 15)
    @ApiModelProperty(value = "主营分类id")
    @Dict(dictTable = "cm_shop_main_category", dicText = "classification_name", dicCode = "id",ds = "slave")
    private java.lang.String categoryId;
	/**评分*/
	@Excel(name = "评分", width = 15)
    @ApiModelProperty(value = "评分")
    private java.lang.String score;
	/**物流评分*/
	@Excel(name = "物流评分", width = 15)
    @ApiModelProperty(value = "物流评分")
    private java.math.BigDecimal expressScore;
	/**服务评分*/
	@Excel(name = "服务评分", width = 15)
    @ApiModelProperty(value = "服务评分")
    private java.math.BigDecimal serverScore;
	/**描述评分*/
	@Excel(name = "描述评分", width = 15)
    @ApiModelProperty(value = "描述评分")
    private java.math.BigDecimal describeScore;
	/**资料是否齐全*/
	@Excel(name = "资料是否齐全", width = 15)
    @ApiModelProperty(value = "资料是否齐全")
    private java.lang.Integer isFull;
	/**关注人数*/
	@Excel(name = "关注人数", width = 15)
    @ApiModelProperty(value = "关注人数")
    private java.lang.Integer favCount;
	/**店铺状态0正常*/
	@Excel(name = "店铺状态0正常", width = 15)
    @ApiModelProperty(value = "店铺状态[同sys_user的状态一致]")
    @Dict(dicCode = "cm_shop_status")
    private String status;
	/**店铺类型(10普通20自营)*/
	@Excel(name = "店铺类型(10普通20自营)", width = 15)
    @ApiModelProperty(value = "店铺类型(10普通20自营)")
    @Dict(dicCode = "shop_type")
    private String storeType;
	/**商品总销量*/
	@Excel(name = "商品总销量", width = 15)
    @ApiModelProperty(value = "商品总销量")
    private java.lang.Integer productSales;
	/**应用id*/
	@Excel(name = "应用id", width = 15)
    @ApiModelProperty(value = "应用id")
    private java.lang.Integer appId;

    @Excel(name = "账号", width = 15)
    @ApiModelProperty(value = "账号")
    private String username;

    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
    /**创建时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
    /**修改时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;

    /**租户id*/
    @Excel(name = "租户id", width = 15)
    @ApiModelProperty(value = "租户id")
    private String tenantId;

    @TableField(exist = false)
    @ApiModelProperty(value = "密码")
    private String password;

    @TableField(exist = false)
    @ApiModelProperty(value = "角色")
    private List<String> selectedroles;
    @TableField(exist = false)
    private String selectedrolesParams;

    @TableField(exist = false)
    @ApiModelProperty(value = "部门")
    private List<String> selecteddeparts;
    @TableField(exist = false)
    private String selecteddepartsParams;
    @ApiModelProperty(value = "许可证")
    private String permit;
    @ApiModelProperty(value = "身份证正面")
    private String certFront;
    @ApiModelProperty(value = "身份证背面")
    private String certBack;
    @ApiModelProperty(value = "门牌照")
    private String doorLicensePlate;
    @ApiModelProperty(value = "类目（美食:CY、助老超市SP、生活服务:SHFW）")
    private String supplierType;
    @ApiModelProperty(value = "服务类型")
    private String serviceType;
    @ApiModelProperty(value = "商家坐标")
    private String coordinate;
    @ApiModelProperty(value = "营业时间")
    private String businessTime;
    @ApiModelProperty(value = "服务标准")
    private String serviceStandard;
    @ApiModelProperty(value = "服务售后详情")
    private String serviceRefundDetails;
    private String sysOrgId;
    //分成比例%
    @TableField(exist = false)
    private Integer revenueSplit;
    @ApiModelProperty(value = "会员编号")
    private String signNum;
}
