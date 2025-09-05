package org.jeecg.common.shop.api.factory;

import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.shop.api.fallback.ShopBaseAPIFallback;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: SysBaseAPIFallbackFactory
 * @author: jeecg-boot
 */
@Component
public class ShopBaseAPIFallbackFactory implements FallbackFactory<IShopBaseAPI> {

    @Override
    public IShopBaseAPI create(Throwable throwable) {
        ShopBaseAPIFallback fallback = new ShopBaseAPIFallback();
        fallback.setCause(throwable);
        return fallback;
    }
}
