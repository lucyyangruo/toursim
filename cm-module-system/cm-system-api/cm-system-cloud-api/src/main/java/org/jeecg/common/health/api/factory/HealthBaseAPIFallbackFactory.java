package org.jeecg.common.health.api.factory;

import org.jeecg.common.health.api.IHealthBaseAPI;
import org.jeecg.common.health.api.fallback.HealthBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class HealthBaseAPIFallbackFactory implements FallbackFactory<IHealthBaseAPI> {

    @Override
    public IHealthBaseAPI create(Throwable throwable) {
        HealthBaseAPIFallback fallback = new HealthBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
