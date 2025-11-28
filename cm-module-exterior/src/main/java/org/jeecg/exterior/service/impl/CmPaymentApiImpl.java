package org.jeecg.exterior.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.exterior.params.CmPrePaidCardParam;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.params.CmRechargeRequestParam;
import org.jeecg.exterior.params.CmRefundRequestParam;
import org.jeecg.exterior.response.CmTxResponse;
import org.jeecg.exterior.util.CmPaymentConfigUtils;
import org.jeecg.exterior.util.CmTxClient;
import org.jeecg.exterior.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class CmPaymentApiImpl implements ICmPaymentApi {

    @Autowired
    private IShopConfigService shopConfigService;
    @Autowired
    private CmPaymentConfigUtils paymentConfigUtils;

    @Override
    public CmGuaranteeConsumeVo guaranteeConsume(CmGuaranteeConsumeParam param) {
        try{
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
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
    public PrepaidCardRespVo prepaidCardsPay(CmPrePaidCardParam param) {
        try{
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("2094", (JSONObject) JSON.toJSON(param),shopConfigService.getConfigByType("pay_url").getContext());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), PrepaidCardRespVo.class);
        }catch (Exception e){
            throw new RuntimeException("储值卡订单核销失败: " + e.getMessage());
        }
    }

    @Override
    public CmRechargeRequestVo rechargeRequest(CmRechargeRequestParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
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
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("2294", (JSONObject) JSON.toJSON(param),paymentConfig.getUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmRefundRequestVo.class);
        }catch (Exception e){
            throw new RuntimeException("退款申请失败: " + e.getMessage());
        }
    }

}
