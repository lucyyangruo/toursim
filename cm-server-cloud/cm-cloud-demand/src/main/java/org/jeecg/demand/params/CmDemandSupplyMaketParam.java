package org.jeecg.demand.params;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/09/11/15:20
 * @Description:
 */
@Data
public class CmDemandSupplyMaketParam {
    /**id*/
    @ApiModelProperty(value = "id")
    private String id;
    /**供应标题*/
    @ApiModelProperty(value = "供应标题")
    private String title;
    /**详细内容*/
    @ApiModelProperty(value = "详细内容")
    private String content;
    /**图片*/
    @ApiModelProperty(value = "图片")
    private String picture;
    private List<String> pictureList;
    /**服务类型*/
    @ApiModelProperty(value = "发布类型")
    @Dict(dicCode = "release_type")
    private String releaseType;
    /**服务类型*/
    @Excel(name = "服务类型", width = 15)
    @ApiModelProperty(value = "服务类型")
    @Dict(dicCode = "service_type")
    private String serviceType;
    /**所属分类*/
    @ApiModelProperty(value = "所属分类")
    @Dict(dicCode = "industry_type")
    private String category;
    /**联系方式*/
    @ApiModelProperty(value = "联系方式")
    private String contact;
    /**报价类型*/
    @ApiModelProperty(value = "报价类型")
    @Dict(dicCode = "quotation_type")
    private String quotationType;
    /**报价*/
    @ApiModelProperty(value = "报价")
    private BigDecimal quotation;
    /**有效期限类型*/
    @ApiModelProperty(value = "有效期限类型")
    @Dict(dicCode = "expiration_type")
    private String expiryDateType;
    /**有效期限*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "有效期限")
    private Date expiryDate;
    /**所属单位*/
    @ApiModelProperty(value = "所属单位")
    private String unit;
    /**所属单位*/
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "demand_state")
    private String supplyState;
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
    /**0表示未删除,1表示删除*/
    @ApiModelProperty(value = "0表示未删除,1表示删除")
    @TableLogic
    private Integer delFlag;
}
