package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 退款申请参数
 */
@Data
public class CmRefundRequestParam {
    @NotNull(message = "商户订单号-退款订单号不能为空")
    private String reqTraceNum;
    @NotNull(message = "原通联订单号不能为空")
    private String orgRespTraceNum;
    @NotNull(message = "退款总金额不能为空")
    private Long orderAmount;
    //营销退款金额
    private Long promotionAmount;
    //订单退款列表
    private List<JSONObject> refundDetail;
    //储值卡核销退款列表
    private List<JSONObject> svcRefundDetail;
    //是否分配储值卡
    private String isFundAllocation;
    //是否允许收款人垫资
    private String isAdvancePay;
    //后台通知地址
    private String respUrl;
    //优惠信息
    private JSONObject chnlDiscAmt;
    //摘要
    private String summary;
    //扩展信息
    private String extendParams;

    public CmRefundRequestParam() {
        this.reqTraceNum = "wxl" + DateUtils.genReqTraceNum();
    }
}
