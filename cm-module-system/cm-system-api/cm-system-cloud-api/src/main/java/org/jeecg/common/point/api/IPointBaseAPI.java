package org.jeecg.common.point.api;

import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.point.api.factory.PointBaseAPIFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 积分服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "IPointBaseAPI", value = ServiceNameConstants.SERVICE_ELDERLY_POINT, fallbackFactory = PointBaseAPIFallbackFactory.class)
public interface IPointBaseAPI {

    @GetMapping("/details/cmElpPointDetails/addPersonPoint")
    void addPersonPoint(@RequestParam("userId") String userId,@RequestParam("source") String source);
}
