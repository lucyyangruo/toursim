package org.jeecg.common.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 移动端商城用户信息
 * @Author: jeecg-boot
 * @Date:   2024-08-27
 * @Version: V1.0
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class CmLiveServeProviderModel implements Serializable {
    private static final long serialVersionUID = 1L;

	/**商户户id*/
    private String supplierId;
    private String userId;
}
