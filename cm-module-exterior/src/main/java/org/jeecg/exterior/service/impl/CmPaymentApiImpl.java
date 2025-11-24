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

    /**
     * 获取通联支付充值链接
     * @param rechargeInfoVo
     * @return
     */
    @Override
    public String getRechargeUrl(RechargeInfoVo rechargeInfoVo) {
        // 1. 校验输入参数合法性
        if (rechargeInfoVo == null || rechargeInfoVo.getRechargeAmount() == null || rechargeInfoVo.getRechargeAmount().trim().isEmpty()) {
            throw new RuntimeException("充值金额不能为空");
        }
        // 2. 将前端传入的元单位金额转换为分单位（解决浮点数精度问题）
        Long amountInFen;
        try {
            // 使用BigDecimal处理高精度计算，避免0.1元转分出现0.999...的问题
            BigDecimal yuanAmount = new BigDecimal(rechargeInfoVo.getRechargeAmount());
            // 元 * 100 转为分，四舍五入取整
            amountInFen = yuanAmount.multiply(new BigDecimal("100")).longValue();
        } catch (NumberFormatException e) {
            throw new RuntimeException("充值金额格式错误，必须为数字", e);
        }

        // 校验转换后的金额有效性（最小0.01元=1分）
        if (amountInFen < 1) {
            throw new RuntimeException("充值金额不能小于0.01元");
        }

        // 3. 构建充值请求参数对象
        CmRechargeRequestParam requestParam = new CmRechargeRequestParam();
        // 收款方标识：固定为平台B2C账户（根据接口文档要求）
        requestParam.setReceiverSignNum("#yunBizUserId_B2C#");
        // 账户类型：01表示簿记账户（接口文档规定，当receiverSignNum为固定值时必填）
        requestParam.setPlatAcctType("01");
        // 后台通知地址：支付结果异步回调接口
        requestParam.setRespUrl(shopConfigService.getConfigByType("recharge_resp_url").getContext());
        // 付款人会员编号：商户系统中的付款用户唯一标识
        //获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        requestParam.setSignNum(sysUser.getId());
        // 订单金额：单位分（订单金额=支付金额+营销金额，此处无营销金额，与支付金额一致）
        requestParam.setOrderAmount(amountInFen);
        //支付金额
        requestParam.setPayAmount(amountInFen);
        //营销金额
        requestParam.setPromotionAmount(0L);
        // 是否处理渠道手续费：0=不处理（仅对账户类型09有效，此处为01可不处理）
        requestParam.setIsHandleChannelFee("0");
        // 商品名称：快捷支付/H5收银台等场景必填
        requestParam.setGoodsName("会员账户充值");
        // 商品描述：补充说明充值用途
        requestParam.setGoodsDesc("平台会员账户充值，可用于购买平台商品");
        // 支付模式配置 微信小程序支付（字符串形式的JSON）
        JSONObject payMode = new JSONObject();
        //微信正扫
        //        payMode.put("SCAN_WEIXIN","");
        // 构建参数Map
        Map<String, Object> wechatParams = new HashMap<>();
        wechatParams.put("acct", rechargeInfoVo.getOpenId());
        // 转换为JSON字符串
        String wechatJson = new JSONObject(wechatParams).toString();
        // 放入支付模式
        payMode.put("WECHATPAY_MINIPROGRAM", wechatJson);
        requestParam.setPayMode(payMode);

        try {
            // 4. 调用支付接口发起充值请求，获取响应
            CmRechargeRequestVo responseVo = rechargeRequest(requestParam);
            // 5. 解析响应中的二维码信息
            if (responseVo == null || responseVo.getChnlFrontParamInfo() == null) {
                throw new RuntimeException("支付接口未返回信息");
            }
            // 将渠道参数信息JSON字符串解析为实体类
            ChnlFrontParamInfo chnlFrontParamInfo = JSON.parseObject(
                    responseVo.getChnlFrontParamInfo(),
                    ChnlFrontParamInfo.class
            );
            // 校验二维码链接有效性
            if (chnlFrontParamInfo == null || chnlFrontParamInfo.getChnlPayInfo() == null) {
                throw new RuntimeException("解析支付信息失败");
            }

            // 返回支付信息
            return chnlFrontParamInfo.getChnlPayInfo();
        } catch (Exception e) {
            // 统一异常处理，封装错误信息
            throw new RuntimeException("获取支付信息失败：" + e.getMessage(), e);
        }
    }
}
