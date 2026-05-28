package org.jeecg.b2b.config;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.dto.LogDTO;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.base.service.BaseCommonService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

/**
 * BaseCommonService 本地实现。
 *
 * cm-boot-base-core JAR 中未包含 BaseCommonServiceImpl（需 BaseCommonMapper + DB），
 * B2B 微服务独立部署时无法访问 system 模块的 mapper。
 * 此实现将操作日志写到 SLF4J，满足 AutoLogAspect 的注入需求。
 */
@Slf4j
@Service
@ConditionalOnMissingBean(BaseCommonService.class)
public class B2bBaseCommonService implements BaseCommonService {

    @Override
    public void addLog(LogDTO logDTO) {
        log.info("[AutoLog] module={} content={} operateType={} userid={}",
                logDTO.getLogType(), logDTO.getLogContent(),
                logDTO.getOperateType(), logDTO.getUserid());
    }

    @Override
    public void addLog(String logContent, Integer logType, Integer operateType, LoginUser user) {
        log.info("[AutoLog] content={} type={} operateType={} user={}",
                logContent, logType, operateType, user == null ? null : user.getUsername());
    }

    @Override
    public void addLog(String logContent, Integer logType, Integer operateType) {
        log.info("[AutoLog] content={} type={} operateType={}", logContent, logType, operateType);
    }
}
