package org.jeecg.exterior.api.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.jeecg.exterior.api.ICmPaymentApi;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.exterior.params.CmRefundRequestParam;
import org.jeecg.exterior.response.CmTxResponse;
import org.jeecg.exterior.util.CmTxClient;
import org.jeecg.exterior.vo.CmGuaranteeConsumeVo;
import org.jeecg.exterior.vo.CmRechargeRequestVo;
import org.jeecg.exterior.vo.CmRefundRequestVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CmPaymentApiImpl implements ICmPaymentApi {

    @Autowired
    private CmPaymentConfig paymentConfig;

    @Override
    public CmGuaranteeConsumeVo guaranteeConsume(CmGuaranteeConsumeParam param) {
        try{
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("2089", (JSONObject) JSON.toJSON(param),paymentConfig.getUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmGuaranteeConsumeVo.class);
        }catch (Exception e){
            throw new RuntimeException("担保消费失败: " + e.getMessage());
        }
    }

    @Override
    public CmRechargeRequestVo rechargeRequest(CmRechargeRequestParam param) {
        try {
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("2096", (JSONObject) JSON.toJSON(param), paymentConfig.getUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmRechargeRequestVo.class);
        }catch (Exception e){
            throw new RuntimeException("充值申请失败: " + e.getMessage());
        }
    }

    @Override
    public CmRefundRequestVo refundRequest(CmRefundRequestParam param) {
        try {
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("2294", (JSONObject) JSON.toJSON(param),"https://ibstest.allinpay.com/yst/yst-service-api/tx/handle");
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmRefundRequestVo.class);
        }catch (Exception e){
            throw new RuntimeException("退款申请失败: " + e.getMessage());
        }
    }

}
