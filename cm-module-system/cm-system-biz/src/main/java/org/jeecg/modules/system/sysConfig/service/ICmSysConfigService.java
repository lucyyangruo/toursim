package org.jeecg.modules.system.sysConfig.service;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.system.sysConfig.entity.CmSysConfig;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;
import java.util.Map;

/**
 * @Description: 小程序配置
 * @Author: jeecg-boot
 * @Date:   2025-04-15
 * @Version: V1.0
 */
public interface ICmSysConfigService extends IService<CmSysConfig> {

    List<Map<String,Object>> querySysConfigTypeList(String roleFlag);

    List<Map<String,Object>> queryRoleTreeList();

    /**
     * 语音处理
     */
    Result<?> voiceDeal(String text);
}
