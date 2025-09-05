package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopApp;
import org.jeecg.shop.entity.CmShopAppWx;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.CmShopAppMapper;
import org.jeecg.shop.mapper.CmShopAppWxMapper;
import org.jeecg.shop.mapper.ShopSettingMapper;
import org.jeecg.shop.service.ICmShopAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: cm_shop_app
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Service
public class CmShopAppServiceImpl extends ServiceImpl<CmShopAppMapper, CmShopApp> implements ICmShopAppService {


    @Autowired
    private CmShopAppWxMapper cmShopAppWxMapper;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    // 保存
    @Override
    public boolean saveApp(CmShopApp cmShopApp) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 1、查询是否已经存在
        CmShopAppWx cmShopAppWx = cmShopAppWxMapper.selectOne(new LambdaQueryWrapper<CmShopAppWx>().eq(CmShopAppWx::getAppId, user.getRelTenantIds()));
        if(cmShopAppWx == null){
           throw new RuntimeException("小程序设置不存在");
        }
        cmShopApp.setId(cmShopAppWx.getWxappId());
        // 2、查询app支付设置信息
        CmShopApp app = baseMapper.selectOne(new LambdaQueryWrapper<CmShopApp>()
                .eq(CmShopApp::getId, cmShopAppWx.getWxappId()));
        String h5PayType = cmShopApp.getH5PayType();
        JsonObject json = new JsonObject();
        json.addProperty("payType", h5PayType);
        json.addProperty("name", "H5");
        json.addProperty("value", "h5");
        JsonObject h5PayTypeJson = new JsonObject();
        h5PayTypeJson.add("h5", json);

        String wxPayType = cmShopApp.getWxPayType();
        JsonObject wxjson = new JsonObject();
        wxjson.addProperty("payType", wxPayType);
        wxjson.addProperty("name", "微信小程序");
        wxjson.addProperty("value", "wx");
        h5PayTypeJson.add("wx", wxjson);
        cmShopApp.setPayType(h5PayTypeJson.toString());
        if (app != null) {
            return SqlHelper.retBool(baseMapper.updateById(cmShopApp));
        }else {
            return SqlHelper.retBool(baseMapper.insert(cmShopApp));
        }
    }

    @Override
    public CmShopApp getShopApp(String key) {
        CmShopApp app = baseMapper.selectOne(new LambdaQueryWrapper<CmShopApp>().eq(CmShopApp::getId, key));
        if (app == null) {
            return new CmShopApp();
        }
        String payType = app.getPayType();
        Gson gson = new Gson();
        Type type = new TypeToken<Map<String, Map<String, String>>>() {}.getType();
        Map<String, Map<String, String>> mapMap = gson.fromJson(payType, type);
        Map<String, String> wx = mapMap.get("wx");
        Map<String, String> h5 = mapMap.get("h5");
        app.setWxPayType(wx.get("payType"));
        app.setH5PayType(h5.get("payType"));
        return app;
    }

    /**
     * 根据支付来源获取相应配置信息
     * @param paySource
     * @return List<String>
     * @author hanbin
     * @date 2024/9/20 11:10
     */
    @Override
    public List<String> getPayType(String paySource){
        CmShopApp app = this.getOne(new LambdaQueryWrapper<>());
        List<String> result = new ArrayList<>();
        if(StringUtils.isNotEmpty(app.getPayType())){
            JSONObject json = JSON.parseObject(app.getPayType());
            String payType = json.getJSONObject(paySource).getString("payType");
            String[] payTypes = payType.split(",");
            for (String paytype : payTypes) {
                result.add(paytype);
            }
        }
        return result;
    }
}
