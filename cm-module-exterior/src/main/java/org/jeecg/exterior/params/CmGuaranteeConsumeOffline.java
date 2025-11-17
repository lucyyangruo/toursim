package org.jeecg.exterior.params;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class CmGuaranteeConsumeOffline {
    @NotNull(message = "实际付款金额不能为空")
    private BigDecimal payPrice;
    @NotNull(message = "会员编码不能为空")
    private String signNum;
    @NotNull(message = "分账标识不能为空")
    //分账标识（1：分账 2：不分账）
    private String flag;
}
