package org.jeecg.exterior.params;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.jeecg.common.util.DateUtils;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
/**
 * 储值卡订单核销请求参数
 * 对应接口：transCode=2094
 */
@Data
public class CmPrePaidCardParam {
    /**
     * 商户订单号
     * 长度50，必填
     */
    @NotBlank(message = "商户订单号不能为空") // 字符串建议用NotBlank更严谨
    private String reqTraceNum;

    /**
     * 收款人列表
     * 储值卡核销收款人列表，必填
     */
    @NotNull(message = "收款人列表不能为空")
    private List<JSONObject> receiverList;

    /**
     * 后台通知地址
     * 长度256，必填
     */
    @NotBlank(message = "后台通知地址不能为空")
    private String respUrl;

    /**
     * 备注
     * 长度100，非必填
     */
    private String remark;

    /**
     * 扩展参数
     * 长度200，非必填
     */
    private String extendParams;

    /**
     * 构造方法：初始化商户订单号
     */
    public CmPrePaidCardParam() {
        this.reqTraceNum = "wxl" + DateUtils.genReqTraceNum();
    }
}
