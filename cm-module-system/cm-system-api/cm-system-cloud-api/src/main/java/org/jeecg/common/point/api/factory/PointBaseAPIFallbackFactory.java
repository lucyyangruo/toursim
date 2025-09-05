package org.jeecg.common.point.api.factory;

import org.jeecg.common.point.api.IPointBaseAPI;
import org.jeecg.common.point.api.fallback.PointBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class PointBaseAPIFallbackFactory implements FallbackFactory<IPointBaseAPI> {

    @Override
    public IPointBaseAPI create(Throwable throwable) {
        PointBaseAPIFallback fallback = new PointBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
