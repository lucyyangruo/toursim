package org.jeecg.shop.params;

import lombok.Data;


@Data
public class CmSupplierParam {
    private String serviceType;
    private String supplierType;
    private Double longitude;
    private Double latitude;
    private Integer pageNo;
    private Integer pageSize;
}
