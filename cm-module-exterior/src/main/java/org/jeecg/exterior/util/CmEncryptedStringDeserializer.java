//package org.jeecg.exterior.util;
//
//import com.fasterxml.jackson.core.JsonParser;
//import com.fasterxml.jackson.databind.DeserializationContext;
//import com.fasterxml.jackson.databind.JsonDeserializer;
//import org.jeecg.common.util.SpringContextUtils;
//import org.jeecg.exterior.config.CmPaymentConfig;
//
//import java.io.IOException;
//
//public class CmEncryptedStringDeserializer extends JsonDeserializer<String> {
//
//    @Override
//    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
//        String value = p.getValueAsString();
//        if (value != null && !value.isEmpty()) {
//            try {
//                CmPaymentConfig config = SpringContextUtils.getBean(CmPaymentConfig.class);
//                return CmSM4Utils.encryptEcb(config.getSecretKey(), value);
//            } catch (Exception e) {
//                throw new RuntimeException("加密失败", e);
//            }
//        }
//        return value;
//    }
//}
