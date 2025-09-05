package org.jeecg.common.health.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.health.api.factory.HealthBaseAPIFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 健康体检服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "healthRemoteApi", value = ServiceNameConstants.SERVICE_HEALTH, fallbackFactory = HealthBaseAPIFallbackFactory.class)
public interface IHealthBaseAPI {

    /**
     * 通过用户id查询最新的健康体检报告
     * @param userId
     * @return
     */
    @GetMapping("/questionnaire/cmHealthExamReports/queryHealthExamReportsByUserId")
    JSONObject queryHealthExamReportsByUserId(@RequestParam("userId") String userId);

    /**
     * 通过id查询体检信息（人体成分检测、骨密度检测）
     * @param id
     * @param type
     * @return
     */
    @GetMapping("/patientApi/queryPersonHealthReportById")
    JSONObject queryPersonHealthReportById(@RequestParam("id") String id,@RequestParam("type") String type);
}
