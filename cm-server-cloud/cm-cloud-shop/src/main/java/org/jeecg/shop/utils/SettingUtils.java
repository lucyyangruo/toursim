package org.jeecg.shop.utils;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.shop.constant.CommonRedisKey;
import org.jeecg.shop.entity.ShopSetting;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.ShopSettingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SettingUtils {

    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private ShopSettingMapper settingMapper;

    private static final String backPackage = "net.jjjshop.common.settings.vo.";
    /**
     * 通过key查找设置信息
     * @param key
     * @return
     * @throws Exception
     */
    public JSONObject getSetting(String key, int appId) {
        String cacheKey = String.format(CommonRedisKey.SETTING_DATA, key, appId);
        // 如果缓存中存在,则返回
        Object object = redisTemplate.opsForValue().get(cacheKey);
        if(object != null){
            //return (JSONObject)object;
        }
        // 先从数据库查询，如果没有，则取默认数据
        ShopSetting setting = settingMapper.selectOne(new LambdaQueryWrapper<ShopSetting>()
                .eq(ShopSetting::getId, key).eq(ShopSetting::getAppId, appId));
        JSONObject result = null;
        try{
            if(setting != null){
                result = JSONObject.parseObject(setting.getSetValue());
            }else{
                Class cla = Class.forName(backPackage + SettingEnum.getClassNameByKey(key));
                Object vo = cla.newInstance();
                result = (JSONObject)JSONObject.toJSON(vo);
            }
            // 存入缓存
            redisTemplate.opsForValue().set(cacheKey, result);
        }catch (Exception e){
            log.info("获取设置异常:", e.getMessage());
        }
        return result;
    }

    /**
     * 保存
     * @param key
     * @param jsonData
     * @return
     */
    public Boolean saveSetting(String key, JSONObject jsonData, int appId){
        ShopSetting setting = settingMapper.selectOne(new LambdaQueryWrapper<ShopSetting>()
                .eq(ShopSetting::getId, key));
        ShopSetting bean = new ShopSetting();
        // 删除缓存
        redisTemplate.delete(String.format(CommonRedisKey.SETTING_DATA, key, appId));
        if(setting == null){
            // 新增
            bean.setId(key);
            bean.setDelFlag(CommonConstant.DEL_FLAG_0);
            bean.setDescription(SettingEnum.getDescriptionByKey(key));
            bean.setSetValue(jsonData.toJSONString());
            return SqlHelper.retBool(settingMapper.insert(bean));
        }else{
            // 修改
            bean.setId(key);
            bean.setSetValue(jsonData.toJSONString());
            return SqlHelper.retBool(settingMapper.updateById(bean));
        }
    }
}
