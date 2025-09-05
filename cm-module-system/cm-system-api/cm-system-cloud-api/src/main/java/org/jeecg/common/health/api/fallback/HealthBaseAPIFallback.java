package org.jeecg.common.health.api.fallback;

import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.health.api.IHealthBaseAPI;



/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class HealthBaseAPIFallback implements IHealthBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public JSONObject queryHealthExamReportsByUserId(String userId) {
        return null;
    }

    @Override
    public JSONObject queryPersonHealthReportById(String personId, String type) {
        return null;
    }
}
