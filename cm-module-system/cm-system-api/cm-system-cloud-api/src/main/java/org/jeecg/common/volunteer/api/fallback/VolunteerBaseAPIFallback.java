package org.jeecg.common.volunteer.api.fallback;

import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.CmLiveServeProviderModel;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.jeecg.common.volunteer.api.IVolunteerBaseAPI;

/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class VolunteerBaseAPIFallback implements IVolunteerBaseAPI {

    @Setter
    private Throwable cause;

    @Override
    public JSONObject queryVolunteerUserById(String id) {
        return null;
    }

    @Override
    public void addZyzServiceRecord(JSONObject volunteerService) {
    }

}
