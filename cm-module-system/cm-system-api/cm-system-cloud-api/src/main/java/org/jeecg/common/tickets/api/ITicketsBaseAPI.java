package org.jeecg.common.tickets.api;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.tickets.api.factory.TicketsBaseAPIFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 票务服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "ticketsRemoteApi", value = ServiceNameConstants.SERVICE_TICKETS, fallbackFactory = TicketsBaseAPIFallbackFactory.class)
public interface ITicketsBaseAPI {

    @GetMapping(value = "/tickets/api/ticket/pushTodayTicketsToGates")
    void pushTodayTicketsToGates();

    @PostMapping(value = "/tickets/api/ticket/verifyTicketsOne")
    void verifyTicketsOne(@RequestBody String parameter);

    @PostMapping(value = "/tickets/api/ticket/verifyTicketsTwo")
    void verifyTicketsTwo(@RequestBody String parameter);

    @GetMapping(value = "/tickets/api/ticket/clearTodayUnopenedUserList")
    void clearTodayUnopenedUserList();

    @GetMapping(value = "/tickets/api/ticket/verifyTicketsAll")
    void verifyTicketsAll();
}
