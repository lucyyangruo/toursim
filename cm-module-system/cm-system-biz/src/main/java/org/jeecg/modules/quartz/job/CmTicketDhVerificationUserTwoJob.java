package org.jeecg.modules.quartz.job;

import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.tickets.api.ITicketsBaseAPI;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 每30分钟轮询闸机，同步已使用的票务
 */
public class CmTicketDhVerificationUserTwoJob implements Job {

    @Autowired
    private ITicketsBaseAPI ticketsBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
        if (MapUtil.isNotEmpty(jobDataMap) && jobDataMap.containsKey("parameter")) {
            String parameter = jobDataMap.getString("parameter");
            if (parameter != null) {
                try {
                    ticketsBaseAPI.verifyTicketsTwo(parameter);
                } catch (Exception e){
                    throw new JobExecutionException("闸机票务核销任务失败",e);
                }
            }
        } else {
            throw new JobExecutionException("闸机票务核销任务失败");
        }
    }

}

