package org.jeecg.common.help.api.factory;

import org.jeecg.common.help.api.IHelpBaseAPI;
import org.jeecg.common.help.api.fallback.HelpBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class HelpBaseAPIFallbackFactory implements FallbackFactory<IHelpBaseAPI> {

    @Override
    public IHelpBaseAPI create(Throwable throwable) {
        HelpBaseAPIFallback fallback = new HelpBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
