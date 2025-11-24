package org.jeecg.exterior.service;

import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmPrePaidCardParam;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.exterior.params.CmRefundRequestParam;
import org.jeecg.exterior.vo.CmGuaranteeConsumeVo;
import org.jeecg.exterior.vo.CmRechargeRequestVo;
import org.jeecg.exterior.vo.CmRefundRequestVo;
import org.jeecg.exterior.vo.PrepaidCardRespVo;

/**
 * 支付API
 */
public interface ICmPaymentApi {
    //储值卡订单核销
    PrepaidCardRespVo prepaidCardsPay(CmPrePaidCardParam param);
    //担保消费
    CmGuaranteeConsumeVo guaranteeConsume(CmGuaranteeConsumeParam param);
    //充值申请
    CmRechargeRequestVo rechargeRequest(CmRechargeRequestParam param);
    //退款申请
    CmRefundRequestVo refundRequest(CmRefundRequestParam param);
    //获取充值二维码链接
    String getRechargeUrl(RechargeInfoVo rechargeInfoVo);
}
