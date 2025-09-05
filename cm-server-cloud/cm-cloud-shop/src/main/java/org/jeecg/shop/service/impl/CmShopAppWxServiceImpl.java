package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopAppWx;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.mapper.CmShopAppWxMapper;
import org.jeecg.shop.mapper.CmShopUserMapper;
import org.jeecg.shop.service.ICmShopAppWxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_shop_app_wx
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
@Service
public class CmShopAppWxServiceImpl extends ServiceImpl<CmShopAppWxMapper, CmShopAppWx> implements ICmShopAppWxService {

    @Autowired
    private CmShopAppWxMapper cmShopAppWxMapper;
    @Autowired
    private CmShopUserMapper cmShopUserMapper;
    @Override
    public Boolean saveShopAppWx(JSONObject jsonData) {
        //获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopAppWx appWx = new CmShopAppWx();
        // 1、查询是否已经存在
        CmShopAppWx cmShopAppWx = cmShopAppWxMapper.selectOne(new LambdaQueryWrapper<CmShopAppWx>().eq(CmShopAppWx::getAppId, sysUser.getRelTenantIds()));
        if(cmShopAppWx == null){
            // 新增操作
            appWx.setAppId(sysUser.getRelTenantIds());
            appWx.setDelFlag(0);
            appWx.setWxappSecret(jsonData.getString("wxappSecret"));
            appWx.setWxappId(jsonData.getString("wxappId"));
            return SqlHelper.retBool(cmShopAppWxMapper.insert(appWx));
        }else {
            // 更新操作
            appWx.setAppId(sysUser.getRelTenantIds());
            appWx.setWxappId(jsonData.getString("wxappId"));
            appWx.setWxappSecret(jsonData.getString("wxappSecret"));
            return SqlHelper.retBool(cmShopAppWxMapper.updateById(appWx));
        }
    }

    @Override
    public JSONObject getShopAppWx() {
        //获取当前用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        JSONObject jsonObject = new JSONObject();
        CmShopAppWx cmShopAppWx = cmShopAppWxMapper.selectOne(new LambdaQueryWrapper<CmShopAppWx>().eq(CmShopAppWx::getAppId, sysUser.getRelTenantIds()));
        if(cmShopAppWx != null){
            jsonObject.put("wxappId", cmShopAppWx.getWxappId());
            jsonObject.put("wxappSecret", cmShopAppWx.getWxappSecret());
        }
        return jsonObject;
    }
}
