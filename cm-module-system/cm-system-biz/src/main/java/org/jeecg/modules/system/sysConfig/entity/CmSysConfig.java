package org.jeecg.modules.system.sysConfig.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 小程序配置
 * @Author: jeecg-boot
 * @Date:   2025-04-15
 * @Version: V1.0
 */
@Data
@TableName("cm_sys_config")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_sys_config对象", description="小程序配置")
public class CmSysConfig implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
	/**角色标识*/
	@Excel(name = "角色标识", width = 15)
    @ApiModelProperty(value = "角色标识")
    private String roleFlag;
	/**标识图标*/
	@Excel(name = "标识图标", width = 15)
    @ApiModelProperty(value = "标识图标")
    private String iconPath;
	/**图标2*/
	@Excel(name = "图标2", width = 15)
    @ApiModelProperty(value = "图标2")
    private String selectedIconPath;
	/**路由*/
	@Excel(name = "路由", width = 15)
    @ApiModelProperty(value = "路由")
    private String pagePath;
	/**名称*/
	@Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String text;
    /**排序*/
	@Excel(name = "排序", width = 15)
    @ApiModelProperty(value = "排序")
    private String orderNum;
	/**创建者*/
    @ApiModelProperty(value = "创建者")
    private String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**更新者*/
    @ApiModelProperty(value = "更新者")
    private String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
	/**删除标识*/
	@Excel(name = "删除标识", width = 15)
    @ApiModelProperty(value = "删除标识")
    @TableLogic
    private String delFlag;
    @ApiModelProperty(value = "类型（tab：页签、page：页面）")
    private String type;
    @ApiModelProperty(value = "页面类型（0：首页、1：我的）")
    private String pageType;
    @ApiModelProperty(value = "跳转来源(wx,h5)")
    private String pageSource;
    @ApiModelProperty(value = "显示/隐藏")
    private String showFlag;
}
