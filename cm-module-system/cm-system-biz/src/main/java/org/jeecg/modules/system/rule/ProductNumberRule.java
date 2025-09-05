package org.jeecg.modules.system.rule;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.math.RandomUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.handler.IFillRuleHandler;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 商品/餐饮编码生成规则
 */
public class ProductNumberRule implements IFillRuleHandler {
    @Override
    public Object execute(JSONObject params, JSONObject formData) {
        String prefix = "CN";
        if (formData != null) {
            String type = formData.getString("type");
            if (CommonConstant.SUPPLIER_SP_ROLE.equals(type)){
                prefix = "SP";
            } else if (CommonConstant.SUPPLIER_CY_ROLE.equals(type)) {
                prefix = "CY";
            }
        }
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
        int random = RandomUtils.nextInt(90) + 10;
        return prefix + format.format(new Date()) + random;
    }

}
