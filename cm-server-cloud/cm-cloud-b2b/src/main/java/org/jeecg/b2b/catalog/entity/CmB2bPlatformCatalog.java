package org.jeecg.b2b.catalog.entity;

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
@TableName("cm_b2b_platform_catalog")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "平台商品目录", description = "平台对门店展示的统一货架，基于供应商报价加价后发布")
public class CmB2bPlatformCatalog implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "平台展示商品名称")
    private String productName;

    @ApiModelProperty(value = "平台展示图片 JSON 数组")
    private String productImages;

    @ApiModelProperty(value = "分类 ID")
    private String categoryId;

    @ApiModelProperty(value = "计量单位")
    private String unit;

    @ApiModelProperty(value = "平台基础刊价（无阶梯时生效）")
    private BigDecimal basePrice;

    @ApiModelProperty(value = "门店最低起订量")
    private Integer minOrderQty;

    @ApiModelProperty(value = "服务费率（默认0，纯差价模式；>0 时叠加在门店结算中）")
    private BigDecimal commissionRate;

    @ApiModelProperty(value = "当前优选供应商报价 ID（平台内部维护，门店不可见）")
    private String preferredQuoteId;

    @ApiModelProperty(value = "状态 1=上架 0=下架 2=售罄")
    private Integer status;

    @ApiModelProperty(value = "排序权重")
    private Integer sortOrder;

    @ApiModelProperty(value = "商品详情（富文本）")
    private String description;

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
