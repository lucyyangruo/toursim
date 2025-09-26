package org.jeecg.demand.params;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 候选
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="候选参数对象", description="候选参数对象")
public class candidateParam implements Serializable {
    private static final long serialVersionUID = 1L;

	/**需求id*/
    @ApiModelProperty(value = "demandId")
    private String demandId;
	/**需求id列表*/
    @ApiModelProperty(value = "供应id列表")
    private List<String> supplierIdList;

}
