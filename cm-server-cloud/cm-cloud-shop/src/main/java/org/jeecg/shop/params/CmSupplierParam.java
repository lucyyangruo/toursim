package org.jeecg.shop.params;

import lombok.Data;


@Data
public class CmSupplierParam {
    //排序类型（distance：距离优先 sales：销量优先）
    private String sortType;
    private String supplierId;
    private String supplierName;
    private Double longitude;
    private Double latitude;
    private String storeType;
    private Integer pageNo;
    private Integer pageSize;
    public CmSupplierParam() {
        this.pageNo = 1;
        this.pageSize = 10;
    }
}
