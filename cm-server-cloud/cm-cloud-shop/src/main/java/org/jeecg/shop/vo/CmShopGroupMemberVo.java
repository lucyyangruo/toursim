package org.jeecg.shop.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 拼单成员信息
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
@Data
public class CmShopGroupMemberVo implements Serializable {
	/**id*/
    private String id;
	/**拼单用户id*/
    private String userId;
    // 用户名称
    private String userName;
	/**是否发起人*/
    private Integer isPromoter;
	/**拼单id*/
    private String groupOrderId;
	/**支付时限*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date paymentLimitTime;
	/**支付状态（0未付/1已付）*/
    @Dict(dicCode = "payment_status")
    private String paymentStatus;
	/**0表示未删除,1表示删除*/
    private Integer delFlag;
}
