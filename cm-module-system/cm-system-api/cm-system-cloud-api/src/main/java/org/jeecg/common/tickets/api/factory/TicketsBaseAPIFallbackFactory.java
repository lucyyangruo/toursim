package org.jeecg.common.tickets.api.factory;

import org.jeecg.common.tickets.api.ITicketsBaseAPI;
import org.jeecg.common.tickets.api.fallback.TicketsBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class TicketsBaseAPIFallbackFactory implements FallbackFactory<ITicketsBaseAPI> {

    @Override
    public ITicketsBaseAPI create(Throwable throwable) {
        TicketsBaseAPIFallback fallback = new TicketsBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
