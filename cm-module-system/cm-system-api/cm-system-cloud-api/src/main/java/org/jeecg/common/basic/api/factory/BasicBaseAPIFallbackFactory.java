package org.jeecg.common.basic.api.factory;

import org.jeecg.common.basic.api.IBasicBaseAPI;
import org.jeecg.common.basic.api.fallback.BasicBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class BasicBaseAPIFallbackFactory implements FallbackFactory<IBasicBaseAPI> {

    @Override
    public IBasicBaseAPI create(Throwable throwable) {
        BasicBaseAPIFallback fallback = new BasicBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
