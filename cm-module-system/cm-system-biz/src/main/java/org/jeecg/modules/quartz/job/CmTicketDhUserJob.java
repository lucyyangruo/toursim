package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.tickets.api.ITicketsBaseAPI;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 凌晨同步当天的票到闸机
 */
@Slf4j
public class CmTicketDhUserJob implements Job {

    @Autowired
    private ITicketsBaseAPI ticketsBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("开始同步当天的票到闸机...");
        try {
            ticketsBaseAPI.pushTodayTicketsToGates();
            log.info("当天票务同步到闸机任务执行完成。");
        } catch (Exception e) {
            log.error("当天票务同步到闸机任务执行失败：", e);
            throw new JobExecutionException("当天票务同步到闸机任务失败", e);
        }
    }

}
