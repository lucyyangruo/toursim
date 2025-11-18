package org.jeecg.common.shop.api.fallback;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.dto.DataLogDTO;
import org.jeecg.common.api.dto.OnlineAuthDTO;
import org.jeecg.common.api.dto.message.*;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.enums.EmailTemplateEnum;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.system.vo.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 进入fallback的方法 检查是否token未设置
 * @author: jeecg-boot
 */
@Slf4j
public class ShopBaseAPIFallback implements IShopBaseAPI {

    @Setter
    private Throwable cause;

    @Override
    public Result<CmShopAppWxModel> getAppWxInfoById(String id) {
        return null;
    }

    @Override
    public Result<CmShopUserModel> getShopUserByUnionId(String id) {
        return null;
    }

    @Override
    public Result<CmShopUserModel> getShopUserByopenId(String id) {
        return null;
    }

    @Override
    public Result<CmShopUserModel> getShopUserById(String id) {
        return null;
    }

    @Override
    public Result<String> editShopUser(CmShopUserModel shopUserModel) {
        return null;
    }

    @Override
    public Result<CmLiveServeProviderModel> getSupplierIdById(String userId) {
        return null;
    }

    @Override
    public Result<String> addShopUser(CmShopUserModel shopUserModel) {
        return null;
    }

    @Override
    public Result<JSONObject> getSetting() {
        return null;
    }

    @Override
    public void orderScheduledTask(String... parameter) {

    }

    @Override
    public void orderCloseTask() {

    }

    @Override
    public JSONObject queryShopUserByUserId(String userId) {
        return null;
    }

    @Override
    public JSONObject querySupplierUserById(String userId) {
        return null;
    }

    @Override
    public void addSupplier(JSONObject jsonObject) {

    }

    @Override
    public void rechargeResultHandle(RechargeNotifyBizVO bizData) {

    }

}
