package org.jeecg.modules.system.rule;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.handler.IFillRuleHandler;

/**
 * 老人需求编码生成规则
 */
public class PersonDemandRule implements IFillRuleHandler {

    @Override
    public Object execute(JSONObject params, JSONObject formData) {
        String prefix = "XQ";
        if (params != null) {
            Object obj = params.get("prefix");
            if (obj != null) prefix = obj.toString();
        }
        String name = formData.getString("name");
        String phone = formData.getString("phone");
        String value = name + prefix;
        if (!StringUtils.isEmpty(phone)) {
            value += phone;
        }
        return value;
    }
}
