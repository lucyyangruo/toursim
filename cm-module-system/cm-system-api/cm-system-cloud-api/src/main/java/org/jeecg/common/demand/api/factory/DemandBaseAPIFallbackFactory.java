package org.jeecg.common.demand.api.factory;

import org.jeecg.common.demand.api.IDemandBaseAPI;
import org.jeecg.common.demand.api.fallback.DemandBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class DemandBaseAPIFallbackFactory implements FallbackFactory<IDemandBaseAPI> {

    @Override
    public IDemandBaseAPI create(Throwable throwable) {
        DemandBaseAPIFallback fallback = new DemandBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
