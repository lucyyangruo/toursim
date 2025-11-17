package org.jeecg.modules.system.vo;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款结果通知业务数据实体
 */
@Data
public class RefundResultNotifyVO {

    /**
     * 退款处理结果状态（原始值为"2"，推测代表失败）
     */
    private String result;

    /**
     * 退款完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime finishTime;

    /**
     * 退款订单金额（单位：分）
     */
    private BigDecimal orderAmount;

    /**
     * 退款响应跟踪号
     */
    private String respTraceNum;

    /**
     * 商户订单号
     */
    private String orgReqTraceNum;

    /**
     * 当前退款请求跟踪号
     */
    private String reqTraceNum;

    /**
     * 退款响应信息
     */
    private String respMsg;

    /**
     * 通联订单号
     */
    private String orgRespTraceNum;
}