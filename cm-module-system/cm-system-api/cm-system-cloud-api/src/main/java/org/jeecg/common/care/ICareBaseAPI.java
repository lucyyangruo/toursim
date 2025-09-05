package org.jeecg.common.care;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.care.factory.CareBaseAPIFallbackFactory;
import org.jeecg.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * 主动关怀服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "careRemoteApi", value = ServiceNameConstants.SERVICE_CARE, fallbackFactory = CareBaseAPIFallbackFactory.class)
public interface ICareBaseAPI {

    @GetMapping("/care/sms/template/verifyPhone")
    Result<String> queryBfActivityList(@RequestParam("mobile") String mobile);

}
