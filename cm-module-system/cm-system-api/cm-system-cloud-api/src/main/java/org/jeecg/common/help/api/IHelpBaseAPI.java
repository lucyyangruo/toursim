package org.jeecg.common.help.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.help.api.factory.HelpBaseAPIFallbackFactory;
import org.jeecg.common.shop.api.factory.ShopBaseAPIFallbackFactory;
import org.jeecg.common.system.vo.CmLiveServeProviderModel;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 帮扶服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "helpRemoteApi", value = ServiceNameConstants.SERVICE_HELP, fallbackFactory = HelpBaseAPIFallbackFactory.class)
public interface IHelpBaseAPI {

    /**
     * 查询帮扶活动列表
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping("/bfApi/queryBfActivityList")
    Result queryBfActivityList(@RequestParam("pageNo") Integer pageNo, @RequestParam("pageSize") Integer pageSize);

    /**
     * 通过活动Id查询详情
     * @param paramMap
     * @return
     */
    @GetMapping("/bfApi/queryBfActivityById")
    Result queryBfActivityById(@RequestParam Map<String, Object> paramMap);

}
