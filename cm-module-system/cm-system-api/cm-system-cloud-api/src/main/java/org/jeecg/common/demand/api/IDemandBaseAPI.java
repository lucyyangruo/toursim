package org.jeecg.common.demand.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.demand.api.factory.DemandBaseAPIFallbackFactory;
import org.jeecg.common.shop.api.factory.ShopBaseAPIFallbackFactory;
import org.jeecg.common.system.vo.CmLiveServeProviderModel;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * 商城服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "demandRemoteApi", value = ServiceNameConstants.SERVICE_DEMAND, fallbackFactory = DemandBaseAPIFallbackFactory.class)
public interface IDemandBaseAPI {

    /**
     * 更新需求状态
     */
    @PutMapping("/demand/cmDemandDemand/updateDemandStatus")
    Result<String> updateDemandStatus();

}
