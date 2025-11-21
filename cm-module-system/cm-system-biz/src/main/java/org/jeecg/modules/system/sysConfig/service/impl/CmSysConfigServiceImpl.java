package org.jeecg.modules.system.sysConfig.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.system.sysConfig.entity.CmSysConfig;
import org.jeecg.modules.system.sysConfig.mapper.CmSysConfigMapper;
import org.jeecg.modules.system.sysConfig.service.ICmSysConfigService;
import org.jeecg.modules.system.sysConfig.utils.IntentRecognizer;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 小程序配置
 * @Author: jeecg-boot
 * @Date:   2025-04-15
 * @Version: V1.0
 */
@Service
public class CmSysConfigServiceImpl extends ServiceImpl<CmSysConfigMapper, CmSysConfig> implements ICmSysConfigService {

    @Override
    public List<Map<String,Object>> querySysConfigTypeList(String roleFlag) {
        return baseMapper.querySysConfigTypeList(roleFlag);
    }

    @Override
    public List<Map<String,Object>> queryRoleTreeList() {
        return baseMapper.querySysConfigRoleList();
    }

    /**
     * 语音处理
     */
    @Override
    public Result<?> voiceDeal(String text) {
        HashMap<String, Object> matchingUrl = IntentRecognizer.getMatchingUrl(text);
        if (ObjectUtil.isNotEmpty(matchingUrl)) {
            return Result.OK((String)matchingUrl.get("info"), matchingUrl);
        } else {
            return Result.OK("对不起，您的问题我还没有理解呢", null);
        }
    }
}
