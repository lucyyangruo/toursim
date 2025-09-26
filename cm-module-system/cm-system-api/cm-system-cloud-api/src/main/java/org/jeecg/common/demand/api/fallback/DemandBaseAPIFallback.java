package org.jeecg.common.demand.api.fallback;

import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.demand.api.IDemandBaseAPI;
import org.jeecg.common.system.vo.CmLiveServeProviderModel;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;

/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class DemandBaseAPIFallback implements IDemandBaseAPI {

    @Setter
    private Throwable cause;


    @Override
    public Result<String> updateDemandStatus() {
        return null;
    }
}
