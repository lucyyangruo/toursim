package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.tickets.api.ITicketsBaseAPI;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 每40分钟轮询闸机，检查并核销已使用的票务(所有)
 */
@Slf4j
public class CmTicketDhVerificationUserAllJob implements Job {

    @Autowired
    private ITicketsBaseAPI ticketsBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("开始执行闸机票务核销任务...");
        try {
            ticketsBaseAPI.verifyTicketsAll();
            log.info("闸机票务核销任务执行完成。");
        } catch (Exception e){
            throw new JobExecutionException("闸机票务核销任务失败",e);
        }
    }

}

