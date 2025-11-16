package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 担保消费参数
 */
@Data
public class CmGuaranteeConsumeParam {
    @NotNull(message = "商户订单号不能为空")
    private String reqTraceNum;
    private List<JSONObject> receiverList;
    @NotNull(message = "商户会员编号-付款人不能为空")
    private String signNum;
    private String goodsType;
    private String bizGoodsNo;
    @NotNull(message = "订单金额不能为空")
    private Long orderAmount;
    private Long payAmount;
    private Long promotionAmount;
    private String reqsUrl;
    private String respUrl;
    private String memberId;
    private String orderValidTime;
    private JSONObject payMode;
    private String goodsName;
    private String summary;
    private String extendParams;
    private String txDistrictCode;
    private String goodsDesc;

    public CmGuaranteeConsumeParam() {
        this.reqTraceNum = "wxl" + DateUtils.genReqTraceNum();
    }
}
