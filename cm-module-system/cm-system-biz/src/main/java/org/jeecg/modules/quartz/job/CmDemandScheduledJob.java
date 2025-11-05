package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.demand.api.IDemandBaseAPI;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;


/**
 * 需求状态定时更新
 */
@Slf4j
public class CmDemandScheduledJob implements Job {

    @Autowired
    private IDemandBaseAPI demandBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("需求状态更新任务开始执行...");
        try {
            // System.out.println("????");
            demandBaseAPI.updateDemandStatus();
            log.info("需求状态更新任务执行完成。");
        } catch (Exception e) {
            log.error("需求状态更新任务执行失败：", e);
            throw new JobExecutionException("需求状态更新任务执行失败", e);
        }
    }
}
