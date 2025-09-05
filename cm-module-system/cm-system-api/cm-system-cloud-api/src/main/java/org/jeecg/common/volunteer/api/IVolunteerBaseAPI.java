package org.jeecg.common.volunteer.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.volunteer.api.factory.VolunteerBaseAPIFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 志愿者服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "volunteerRemoteApi", value = ServiceNameConstants.SERVICE_VOLUNTEER, fallbackFactory = VolunteerBaseAPIFallbackFactory.class)
public interface IVolunteerBaseAPI {

    @GetMapping("/cmZyzPerson/cmZyzPerson/queryByUserId")
    JSONObject queryVolunteerUserById(@RequestParam(name="userId") String userId);

    @PostMapping("/cmZyzPerson/cmZyzService/addZyzServiceRecord")
    void addZyzServiceRecord(JSONObject jsonObject);
}
