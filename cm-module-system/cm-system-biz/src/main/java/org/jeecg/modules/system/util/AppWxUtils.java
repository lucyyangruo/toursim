package org.jeecg.modules.system.util;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.alibaba.fastjson.JSONObject;
import com.jeecg.weibo.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.mqtoken.UserTokenContext;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.system.vo.CmShopAppWxModel;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.jeecg.common.system.vo.PointsVo;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 维信小程序工具类
 */
@Configuration
public class AppWxUtils {

    private static ThreadPoolExecutor executor = new ThreadPoolExecutor(3,10,200, TimeUnit.SECONDS, new ArrayBlockingQueue<>(10));
    @Value("${wx.appId}")
    private String appId;
    @Value("${wx.secret}")
    private String secret;

    @Bean
    public WxMaConfig wxMaConfig() {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        // 临时放入，支付会再次设置
        config.setAppid(appId);
        config.setSecret(secret);
        return config;
    }


    @Bean
    public WxMaService wxMaService(WxMaConfig maConfig) {
        WxMaService service = new WxMaServiceImpl();
        service.addConfig(maConfig.getAppid(), maConfig);
        return service;
    }

//    public String getConfig(WxMaService wxMaService, String appId){
//        if(appId == null){
//            throw new BusinessException("未设置微信小程序参数");
//        }
//        UserTokenContext.setToken(getTemporaryToken());
//        IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
//        Result<CmShopAppWxModel> result = shopBaseAPI.getAppWxInfoById(appId);
//        UserTokenContext.remove();
//        CmShopAppWxModel appWx  = result.getResult();
//        if(appWx == null || StringUtils.isEmpty(appWx.getWxappId())){
//            throw new BusinessException("未设置微信小程序参数");
//        }
//        try{
//            wxMaService.switchoverTo(appWx.getWxappId());
//        }catch (Exception e) {
//            WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
//            config.setAppid(appWx.getWxappId());
//            config.setSecret(appWx.getWxappSecret());
//            wxMaService.addConfig(appWx.getWxappId(), config);
//        }
//        return appWx.getWxappId();
//    }

    public CmShopAppWxModel getConfig(WxMaService wxMaService){
        if(appId == null){
            throw new BusinessException("未设置微信小程序参数");
        }
        UserTokenContext.setToken(getTemporaryToken());
        IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
        Result<CmShopAppWxModel> result = shopBaseAPI.getAppWxInfoById("001");
        UserTokenContext.remove();
        CmShopAppWxModel appWx  = result.getResult();
        if(appWx == null || StringUtils.isEmpty(appWx.getWxappId())){
            throw new BusinessException("未设置微信小程序参数");
        }
        try{
            wxMaService.switchoverTo(appWx.getWxappId());
        }catch (Exception e) {
            WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
            config.setAppid(appWx.getWxappId());
            config.setSecret(appWx.getWxappSecret());
            wxMaService.addConfig(appWx.getWxappId(), config);
        }
        return appWx;
    }

    /**
     * 获取临时令牌
     *
     * 模拟登陆接口，获取模拟 Token
     * @return
     */
    public static String getTemporaryToken() {
        RedisUtil redisUtil = SpringContextUtils.getBean(RedisUtil.class);
        //模拟登录生成临时Token
        //参数说明：第一个参数是用户名、第二个参数是密码的加密串
        String token = JwtUtil.sign("admin", "cb362cfeefbf3d8d");
        // 设置Token缓存有效时间为 5 分钟
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, 5 * 60 * 1000);
        return token;
    }

    /**
     * 通过unionid查找用户
     *
     * @param unionId
     * @return
     */
    public CmShopUserModel getUserByUnionId(String unionId) {
        if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(unionId)) {
            UserTokenContext.setToken(getTemporaryToken());
            IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
            Result<CmShopUserModel> result =  shopBaseAPI.getShopUserByUnionId(unionId);
            UserTokenContext.remove();
            return result.getResult();
        }
        return null;
    }

    /**
     * 通过openid查找用户
     *
     * @param openId
     * @return
     */
    public static CmShopUserModel getUserByOpenId(String openId) {
        if (com.baomidou.mybatisplus.core.toolkit.StringUtils.isNotBlank(openId)) {
            UserTokenContext.setToken(getTemporaryToken());
            IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
            Result<CmShopUserModel> result =  shopBaseAPI.getShopUserByopenId(openId);
            UserTokenContext.remove();
            return result.getResult();
        }
        return null;
    }

   /**
    * 新增app用户
    * @param shopUserModel
    * @return Result<String>
    * @author hanbin
    * @date 2024/9/19 17:04
    */
    public static void addShopUser(CmShopUserModel shopUserModel) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                UserTokenContext.setToken(getTemporaryToken());
                IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
                Result<String>  result = shopBaseAPI.addShopUser(shopUserModel);
                UserTokenContext.remove();
            }
        });


    }

    /**
     * 注册之后的操作
     * @param userId
     * @return Boolean
     * @author hanbin
     * @date 2024/9/19 17:05
     */
    public Boolean afterReg(String userId) {
        UserTokenContext.setToken(getTemporaryToken());
        IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
        Result<JSONObject> result = shopBaseAPI.getSetting();
        UserTokenContext.remove();
        JSONObject setting = result.getResult();
        PointsVo pointsVo = setting.toJavaObject(PointsVo.class);
        if (pointsVo.getRegisterPoints() > 0) {
            setIncPoints(userId, pointsVo.getRegisterPoints(), "新用户注册赠送", true);
        }
        return true;
    }

    /**
     * 累积用户的可用积分
     */
    public void setIncPoints(String userId, Integer points, String description, Boolean upgrade)
    {
        UserTokenContext.setToken(getTemporaryToken());
        IShopBaseAPI shopBaseAPI = SpringContextUtils.getBean(IShopBaseAPI.class);
        Result<CmShopUserModel> result = shopBaseAPI.getShopUserById(userId);
        CmShopUserModel user = result.getResult();
        // 更新用户可用积分
        Integer userPoints = 0;
        if(user.getPoints() + points > 0){
            userPoints = user.getPoints() + points;
        }
        user.setPoints(userPoints);
        shopBaseAPI.editShopUser(user);
        // 用户总积分
        if(points > 0){
            user.setTotalPoints(points);
            shopBaseAPI.editShopUser(user);
        }
        UserTokenContext.remove();
    }
}
