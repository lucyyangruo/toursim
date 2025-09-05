package org.jeecg.modules.system.rule;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.RandomUtils;
import org.jeecg.common.handler.IFillRuleHandler;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.system.mapper.SysCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 填值规则Demo：生成订单号
 * 【测试示例】
 */
public class JobNumberRule implements IFillRuleHandler {
    private int nextNumber  = 1;

    @Override
    public Object execute(JSONObject params, JSONObject formData) {
        RedisUtil redisUtil = (RedisUtil) SpringContextUtils.getBean("redisUtil");
        String prefix = "CM";
        int NUMBER_LENGTH = 6;
        if (params != null) {
            Object obj = params.get("prefix");
            Object numLength = params.get("numLength");
            if (oConvertUtils.isNotEmpty(obj)) {
                prefix = obj.toString();
            }
            if (oConvertUtils.isNotEmpty(numLength)) {
                NUMBER_LENGTH =Integer.parseInt(numLength.toString());
            }
        }
        nextNumber = Integer.parseInt(String.valueOf(redisUtil.incr("JOB_NUMBER_ADD", 1)));
        String number = String.format("%s%0" + (NUMBER_LENGTH - prefix.length()) + "d", prefix, nextNumber);
        return number;
    }
}
