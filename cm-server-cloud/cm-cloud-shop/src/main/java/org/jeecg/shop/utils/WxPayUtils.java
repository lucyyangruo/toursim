package org.jeecg.shop.utils;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.shop.controller.CmShopAppController;
import org.jeecg.shop.entity.CmShopApp;
import org.jeecg.shop.entity.CmShopAppWx;
import org.jeecg.shop.service.ICmShopAppService;
import org.jeecg.shop.service.ICmShopAppWxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * 维信小程序工具类
 */
@Configuration
public class WxPayUtils {

    @Lazy
    @Autowired
    private ICmShopAppService appService;
    @Lazy
    @Autowired
    private ICmShopAppWxService appWxService;

    @Bean
    public WxPayService wxPayService() {
        WxPayService wxPayService = new WxPayServiceImpl();
        WxPayConfig payConfig = new WxPayConfig();
        payConfig.setMchId("jjjshop");
        wxPayService.addConfig("jjjshop", payConfig);
        return wxPayService;
    }

    public String getConfig(WxPayService wxPayService, String paySource, Integer appId){
        CmShopApp app = appService.getById(appId);
        if(app == null || StringUtils.isEmpty(app.getMchid())){
            throw new JeecgBootException("未设置微信支付");
        }
        String mchIdKey = "";
        if ("mp".equals(paySource) || "h5".equals(paySource)) {
            mchIdKey = "mp";
        } else if ("wx".equals(paySource)) {
            mchIdKey = "wx";
        } else if ("android".equals(paySource) || "ios".equals(paySource)) {
            mchIdKey = "open";
        }
        mchIdKey = app.getMchid() + "_" + mchIdKey;
        try{
            wxPayService.switchoverTo(mchIdKey);
        }catch (Exception e){
            WxPayConfig payConfig = new WxPayConfig();
            payConfig.setMchId(StringUtils.trimToNull(app.getMchid()));
            payConfig.setMchKey(StringUtils.trimToNull(app.getApikey()));
            payConfig.setApiV3Key(StringUtils.trimToNull(app.getApikey()));
            payConfig.setSubAppId(null);
            payConfig.setSubMchId(null);
            payConfig.setKeyContent(app.getP12());
            if(app.getKeyPem() != null && app.getCertPem() != null){
                payConfig.setPrivateKeyContent(app.getKeyPem().getBytes());
                payConfig.setPrivateCertContent(app.getCertPem().getBytes());
            }
            // 可以指定是否使用沙箱环境
            payConfig.setUseSandboxEnv(false);
            if ("mp".equals(paySource) || "h5".equals(paySource)) {
            }else if ("wx".equals(paySource)) {
                CmShopAppWx appWx = appWxService.getById(appId);
                payConfig.setAppId(StringUtils.trimToNull(appWx.getWxappId()));
            }
            if(app.getWxPayKind() == 3){
                Verifier verifier = null;
                try {
                    verifier = payConfig.getVerifier();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    throw new JeecgBootException("v3证书错误，请检查或重试");
                }
                String serialNo = verifier.getValidCertificate().getSerialNumber().toString(16).toUpperCase();
                if(StringUtils.isEmpty(serialNo)){
                    throw new JeecgBootException("v3证书错误，请检查或重试");
                }
                appService.update(new LambdaUpdateWrapper<CmShopApp>().eq(CmShopApp::getId,app.getId()).set(CmShopApp::getWechatpaySerial, serialNo));
            }
            wxPayService.addConfig(mchIdKey, payConfig);
        }
        return mchIdKey;
    }
}
