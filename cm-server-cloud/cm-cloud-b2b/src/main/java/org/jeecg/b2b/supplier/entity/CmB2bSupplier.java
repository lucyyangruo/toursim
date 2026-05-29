package org.jeecg.b2b.supplier.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cm_b2b_supplier")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "B2B供应商", description = "B2B集采平台供应商主表")
public class CmB2bSupplier implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "供应商名称（公司名）")
    private String supplierName;

    @ApiModelProperty(value = "认证类型 PERSONAL/MERCHANT/SUPPLIER")
    private String authType;

    @ApiModelProperty(value = "logo文件ID或URL")
    private String logoId;

    @ApiModelProperty(value = "供应商店铺类别 1=普通 2=自营 3=文旅优选")
    private Integer storeType;

    @ApiModelProperty(value = "主营类别")
    private String mainCategory;

    @ApiModelProperty(value = "联系人姓名")
    private String contactPerson;

    @ApiModelProperty(value = "联系电话")
    private String contactPhone;

    @ApiModelProperty(value = "联系邮箱")
    private String contactEmail;

    @ApiModelProperty(value = "省份")
    private String province;

    @ApiModelProperty(value = "城市")
    private String city;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "营业执照图片URL")
    private String businessLicense;

    @ApiModelProperty(value = "经营品类（多个，逗号分隔）")
    private String categoryIds;

    @ApiModelProperty(value = "银行账号")
    private String bankAccount;

    @ApiModelProperty(value = "开户行")
    private String bankName;

    @ApiModelProperty(value = "开户行号")
    private String bankNo;

    @ApiModelProperty(value = "简介")
    private String description;

    @ApiModelProperty(value = "店铺照片，多张")
    private String storePhotos;

    @ApiModelProperty(value = "地图地址")
    private String mapAddress;

    @ApiModelProperty(value = "地图坐标")
    private String coordinate;

    @ApiModelProperty(value = "入驻状态 0=待审 1=已通过 2=已拒绝 3=已停用")
    private Integer status;

    @ApiModelProperty(value = "审核状态 0=待审核 1=审核通过 2=审核拒绝")
    private Integer reviewStatus;

    @ApiModelProperty(value = "业务状态 0=待启用 1=启用 2=停用")
    private Integer operationStatus;

    @ApiModelProperty(value = "申请来源 LOGIN/QR_CODE/PUBLIC_FORM")
    private String applySource;

    @ApiModelProperty(value = "认领令牌摘要")
    private String claimToken;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "认领令牌过期时间")
    private Date claimExpireTime;

    @ApiModelProperty(value = "审核备注")
    private String reviewRemark;

    @ApiModelProperty(value = "审核人")
    private String reviewer;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审核时间")
    private Date reviewTime;

    @ApiModelProperty(value = "登录账号（平台分配）")
    private String loginAccount;

    @ApiModelProperty(value = "关联 cm_supply_supplier.id（可选）")
    private String supplySourceId;

    @ApiModelProperty(value = "信用额度（预留）")
    private BigDecimal creditLimit;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "修改人")
    private String updateBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;

    @TableLogic
    @ApiModelProperty(value = "删除标志 0=正常 1=删除")
    private Integer delFlag;
}
