package org.jeecg.common.care.factory;

import org.jeecg.common.care.ICareBaseAPI;
import org.jeecg.common.care.fallback.CareBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class CareBaseAPIFallbackFactory implements FallbackFactory<ICareBaseAPI> {

    @Override
    public ICareBaseAPI create(Throwable throwable) {
        CareBaseAPIFallback fallback = new CareBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
