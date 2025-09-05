package org.jeecg.common.volunteer.api.factory;

import org.jeecg.common.volunteer.api.IVolunteerBaseAPI;
import org.jeecg.common.volunteer.api.fallback.VolunteerBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class VolunteerBaseAPIFallbackFactory implements FallbackFactory<IVolunteerBaseAPI> {

    @Override
    public IVolunteerBaseAPI create(Throwable throwable) {
        VolunteerBaseAPIFallback fallback = new VolunteerBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
