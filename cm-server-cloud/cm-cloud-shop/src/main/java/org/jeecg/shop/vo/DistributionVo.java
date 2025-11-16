package org.jeecg.shop.vo;

import lombok.Data;
import java.util.List;

/**
 * 分账设置VO
 */
@Data
public class DistributionVo {
    private String modeType;
    private String lnstructions;
    private Integer ratio;
    private List<SupplierRatioVo> supplierRatioList;
}
