package org.jeecg.common.tickets.api.fallback;

import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.CmLiveServeProviderModel;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.jeecg.common.tickets.api.ITicketsBaseAPI;

/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class TicketsBaseAPIFallback implements ITicketsBaseAPI {

    @Setter
    private Throwable cause;

    @Override
    public void pushTodayTicketsToGates() {

    }

    @Override
    public void verifyTicketsOne(String parameter) {

    }

    @Override
    public void verifyTicketsTwo(String parameter) {

    }

    @Override
    public void clearTodayUnopenedUserList() {

    }

    @Override
    public void verifyTicketsAll() {

    }
}
