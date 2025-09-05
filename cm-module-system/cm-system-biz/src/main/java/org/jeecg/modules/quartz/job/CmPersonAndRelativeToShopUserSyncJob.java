package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.basic.api.IBasicBaseAPI;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 同步老人信息和亲属信息到商诚用户表
 */
@Slf4j
public class CmPersonAndRelativeToShopUserSyncJob implements Job {

    @Autowired
    private IBasicBaseAPI basicBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("开始同步老人信息和亲属信息到商诚用户表...");
        try {
            basicBaseAPI.syncPersonInfoToShopUser();
            log.info("老人信息同步完成");
            basicBaseAPI.syncRelativeInfoToShopUser();
            log.info("亲属信息同步完成");
        } catch (Exception e) {
            log.error("同步老人信息和亲属信息到商诚用户表时发生错误：", e);
            throw new JobExecutionException("同步老人信息和亲属信息到商诚用户表失败", e);
        } finally {
            log.info("同步老人信息和亲属信息到商诚用户表结束。");
        }
    }
}
