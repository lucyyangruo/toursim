package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;

import java.util.List;

/**
 * 担保消费参数
 */
@Data
public class CmGuaranteeConsumeParam {
    private String reqTraceNum;
    private List<JSONObject> receiverList;
    private String signNum;
    private String goodsType;
    private String bizGoodsNo;
    private String orderAmount;
    private String payAmount;
    private String promotionAmount;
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
