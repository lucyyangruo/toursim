package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.tickets.api.ITicketsBaseAPI;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 每晚23:00清空当天未开门用户
 */
@Slf4j
public class CmTicketClearDhUserJob implements Job {

    @Autowired
    private ITicketsBaseAPI ticketsBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("开始清空当天未开门用户...");
        try {
            ticketsBaseAPI.clearTodayUnopenedUserList();
            log.info("清空当天未开门用户任务执行完成。");
        } catch (Exception e) {
            log.error("清空当天用户任务执行失败：", e);
            throw new JobExecutionException("清空当天未开门用户任务失败", e);
        }
    }

}
