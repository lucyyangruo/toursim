package org.jeecg.shop.vo;

import lombok.Data;

@Data
public class SupplierCapitalParam {
    private String startDay;
    private String endDay;
    private String flowType;
    private String supplierId;
    private Integer pageNo;
    private Integer pageSize;

    public SupplierCapitalParam(String startDay, String endDay, String flowType, String supplierId, Integer pageNo, Integer pageSize) {
        this.startDay = startDay;
        this.endDay = endDay;
        this.flowType = flowType;
        this.supplierId = supplierId;
        this.pageNo = pageNo == null ? 1 : pageNo;
        this.pageSize = pageSize == null ? 10 : pageSize;
    }
}
