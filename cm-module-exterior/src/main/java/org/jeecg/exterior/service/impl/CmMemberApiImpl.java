package org.jeecg.exterior.service.impl;

import cn.hutool.core.date.format.FastDateFormat;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.entity.ShopConfig;
import org.jeecg.exterior.service.ICmMemberApi;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.params.*;
import org.jeecg.exterior.response.CmTxResponse;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.exterior.util.CmPaymentConfigUtils;
import org.jeecg.exterior.util.CmSM2Utils;
import org.jeecg.exterior.util.CmSM4Utils;
import org.jeecg.exterior.util.CmTxClient;
import org.jeecg.exterior.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.util.*;

@Service
public class CmMemberApiImpl implements ICmMemberApi {

    @Autowired
    private CmPaymentConfigUtils paymentConfigUtils;

    @Override
    public CmEnterpriseMemberVo openAnAccount(CmEnterpriseRealNameParam param) {
        try{
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            param.setReqTraceNum(DateUtils.genReqTraceNum());
            param.setMemberRole("收款方");
            String legalPersonCerNum = param.getEnterpriseBaseInfo().getLegalPersonCerNum();
            String acctNum = param.getBankAcctDetail().getAcctNum();
            if (oConvertUtils.isNotEmpty(legalPersonCerNum)){
                param.getEnterpriseBaseInfo().setLegalPersonCerNum(CmSM4Utils.encryptEcb(paymentConfig.getSecretKey(), legalPersonCerNum));
            }
            if (oConvertUtils.isNotEmpty(acctNum)){
                param.getBankAcctDetail().setAcctNum(CmSM4Utils.encryptEcb(paymentConfig.getSecretKey(), acctNum));
            }
            param.setNotifyUrl(paymentConfig.getOpenAccountCallbackUrl());
            CmTxResponse txResponse = txClient.sendRequest("1020", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmEnterpriseMemberVo.class);
        }catch (Exception e){
            throw new RuntimeException("会员实名开户: " + e.getMessage());
        }
    }

    @Override
    public CmMemberUploadVo payUpload(MultipartFile file, String fileType) {
        CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
        CmMemberUploadVo payUploadVo = null;
        try {
            String timestamp = FastDateFormat.getInstance("yyyy-MM-dd HH:mm:ss").format(new Date());

            // 创建HttpClient
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(paymentConfig.getFileUploadUrl());

            MultipartEntityBuilder builder = MultipartEntityBuilder.create().setCharset(StandardCharsets.UTF_8);
            builder.setMode(HttpMultipartMode.RFC6532);

            /* 绑定文件参数，使用MultipartFile的输入流 */
            builder.addBinaryBody("file", file.getInputStream(), ContentType.MULTIPART_FORM_DATA, file.getOriginalFilename());
            builder.addTextBody("appId", paymentConfig.getAppId());
            builder.addTextBody("fileType", fileType);
            builder.addTextBody("timestamp", timestamp);

            // 计算MD5开始
            String md5 = getFileMD5(file.getInputStream());
            builder.addTextBody("md5", md5);
            // 计算MD5结束

            // 加签开始
            String srcMsg = paymentConfig.getAppId() + fileType + md5 + timestamp;
            PrivateKey privateKey = CmSM2Utils.privKeySM2FromBase64Str(paymentConfig.getPrivateKeyStr());
            String sign = CmSM2Utils.sign(privateKey, srcMsg);
            builder.addTextBody("sign", sign);
            // 加签结束

            HttpEntity entity = builder.build();
            httpPost.setEntity(entity);

            // 执行提交
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity responseEntity = response.getEntity();
            if (responseEntity != null) {
                CmTxResponse txResponse = JSON.parseObject(EntityUtils.toString(responseEntity, StandardCharsets.UTF_8), CmTxResponse.class);
                if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                    throw new RuntimeException(txResponse.getMsg());
                }
                payUploadVo = JSON.parseObject(txResponse.getBizData(), CmMemberUploadVo.class);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return payUploadVo;
    }

    @Override
    public CmEnterpriseMemberVo memberInfoSupplement(CmMemberInfoSupplementParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            param.setNotifyUrl(paymentConfig.getMemberInfoSupplementCallbackUrl());
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("1022", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmEnterpriseMemberVo.class);
        }catch (Exception e){
            throw new RuntimeException("会员资料补录: " + e.getMessage());
        }
    }

    @Override
    public CmProtocolSignVo protocolSign(CmProtocolSignParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            param.setNotifyUrl(paymentConfig.getProtocolSignCallbackUrl());
            param.setJumpUrl(paymentConfig.getProtocolSignJumpUrl());
            //协议类型(1 簿记账户  2 支付账户)
            param.setAgreementType("1");
            //跳转页面类型(1-H5页面 2-小程序页面)
            param.setJumpPageType("1");
            CmTxResponse txResponse = txClient.sendRequest("1050",(JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmProtocolSignVo.class);
        } catch (Exception e) {
            throw new RuntimeException("协议签约失败: " + e.getMessage());
        }
    }

    @Override
    public CmMemberInfoVo queryMemberInfo(CmMemberInfoParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("1027", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmMemberInfoVo.class);
        }catch (Exception e){
            throw new RuntimeException("会员信息查询失败: " + e.getMessage());
        }
    }

    @Override
    public CmApplyBindPhoneVo applyBindPhone(CmApplyBindPhoneParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("1030", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmApplyBindPhoneVo.class);
        }catch (Exception e){
            throw new RuntimeException("会员绑定手机号申请失败: " + e.getMessage());
        }
    }

    @Override
    public CmConfirmPhoneBindingVo confirmPhoneBinding(CmConfirmPhoneBindingParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("1032", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmConfirmPhoneBindingVo.class);
        } catch (Exception e) {
            throw new RuntimeException("确认绑定/解绑手机号失败: " + e.getMessage());
        }
    }

    @Override
    public CmApplyUnBindPhoneVo applyUnbindPhone(CmApplyUnBindPhoneParam param) {
        try {
            CmPaymentConfig paymentConfig = paymentConfigUtils.buildDynamicPaymentConfig();
            CmTxClient txClient = new CmTxClient(paymentConfig);
            CmTxResponse txResponse = txClient.sendRequest("1031", (JSONObject) JSON.toJSON(param), paymentConfig.getMemberUrl());
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())){
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmApplyUnBindPhoneVo.class);
        }catch (Exception e){
            throw new RuntimeException("会员解绑手机号申请失败: " + e.getMessage());
        }
    }

    public static String getFileMD5(InputStream in) throws IOException {
        if (in == null) {
            return null;
        }
        MessageDigest digest = null;
        byte buffer[] = new byte[1024];
        int len;
        try {
            digest = MessageDigest.getInstance("MD5");
            while ((len = in.read(buffer, 0, 1024)) != -1) {
                digest.update(buffer, 0, len);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        byte[] bytes = Base64.getEncoder().encode(digest.digest());
        return new String(bytes);
    }

}
