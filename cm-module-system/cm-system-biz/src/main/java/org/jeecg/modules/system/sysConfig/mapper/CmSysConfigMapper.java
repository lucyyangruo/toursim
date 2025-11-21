package org.jeecg.modules.system.sysConfig.mapper;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONArray;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.sysConfig.entity.CmSysConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 小程序配置
 * @Author: jeecg-boot
 * @Date:   2025-04-15
 * @Version: V1.0
 */
public interface CmSysConfigMapper extends BaseMapper<CmSysConfig> {

    List<Map<String,Object>> querySysConfigTypeList(@Param("roleFlag") String roleFlag);

    List<Map<String,Object>> querySysConfigRoleList();
}
