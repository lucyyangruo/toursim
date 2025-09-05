package org.jeecg.shop.params;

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
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 商家门店参数对象
 */
@Data
@ApiModel(value="商家门店参数对象")
public class CmLiveStoreParam {
    @ApiModelProperty(value = "门店名称",required = true)
    @NotBlank(message = "门店名称不能为空")
    private String storeName;
    @ApiModelProperty(value = "门店logo图片",required = true)
    @NotBlank(message = "门店logo图片不能为空")
    private String logoImageUrl;
    @ApiModelProperty(value = "负责人")
    private String linkman;
    @ApiModelProperty(value = "联系电话")
    private String phone;
    @ApiModelProperty(value = "营业时间")
    private String shopHours;
    @ApiModelProperty(value = "详细地址")
    private String address;
    @ApiModelProperty(value = "门店简介")
    private String summary;
}
