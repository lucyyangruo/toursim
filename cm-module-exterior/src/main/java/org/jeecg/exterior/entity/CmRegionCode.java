package org.jeecg.exterior.entity;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 省市地区码
 */
@Data
public class CmRegionCode {
    @Excel(name = "ID")
    private String code;
    @Excel(name = "INFONAME")
    private String name;
}
