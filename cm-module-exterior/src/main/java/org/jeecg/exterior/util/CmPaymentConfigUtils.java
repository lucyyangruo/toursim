package org.jeecg.exterior.util;

import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.entity.ShopConfig;
import org.jeecg.exterior.service.IShopConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CmPaymentConfigUtils {

    @Autowired
    private IShopConfigService shopConfigService;

    public CmPaymentConfig buildDynamicPaymentConfig() {
        CmPaymentConfig dynamicConfig = new CmPaymentConfig();
        Map<String, ShopConfig> configMap = getConfigMap(CmResponseConstant.PAYMENT_CONFIG_TYPES);
        dynamicConfig.setAllinpayPublicKeyStr(getConfigContext(configMap, "allinpay-public-key-str"));
        dynamicConfig.setQueryUrl(getConfigContext(configMap, "query-url"));
        dynamicConfig.setSpAppId(getConfigContext(configMap, "sp-app-id"));
        dynamicConfig.setAppId(getConfigContext(configMap, "app-id"));
        dynamicConfig.setSecretKey(getConfigContext(configMap, "secret-key"));
        dynamicConfig.setFileDownloadUrl(getConfigContext(configMap, "download-url"));
        dynamicConfig.setPrivateKeyStr(getConfigContext(configMap, "private-key-str"));
        dynamicConfig.setFormat(getConfigContext(configMap, "format"));
        dynamicConfig.setCharset(getConfigContext(configMap, "charset"));
        dynamicConfig.setSignType(getConfigContext(configMap, "sign-type"));
        dynamicConfig.setVersion(getConfigContext(configMap, "version"));
        dynamicConfig.setMemberUrl(getConfigContext(configMap, "open_account_url"));
        dynamicConfig.setUrl(getConfigContext(configMap, "pay_url"));
        dynamicConfig.setFileUploadUrl(getConfigContext(configMap, "upload_url"));
        dynamicConfig.setOpenAccountCallbackUrl(getConfigContext(configMap, "open_account_callback_url"));
        dynamicConfig.setProtocolSignCallbackUrl(getConfigContext(configMap, "protocol_sign_callback_url"));
        dynamicConfig.setProtocolSignJumpUrl(getConfigContext(configMap, "protocol_sign_jump_url"));
        dynamicConfig.setMemberInfoSupplementCallbackUrl(getConfigContext(configMap, "member_info_supplement_callback_url"));
        return dynamicConfig;
    }

    private Map<String, ShopConfig> getConfigMap(List<String> configTypes) {
        List<ShopConfig> configs = shopConfigService.getConfigsByTypes(configTypes);
        return configs.stream().collect(Collectors.toMap(ShopConfig::getFlag, Function.identity()));
    }

    private static String getConfigContext(Map<String, ShopConfig> configMap, String configType) {
        ShopConfig config = configMap.get(configType);
        return config != null ? config.getContext() : null;
    }
}

