package org.jeecg.modules.quartz.job;

import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;


/**
 * 商诚订单(自动确认收货，订单结算)
 */
@Slf4j
public class CmShopOrderScheduledJob implements Job {

    @Autowired
    private IShopBaseAPI shopBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        JobDataMap jobDataMap = jobExecutionContext.getMergedJobDataMap();
        log.info("商诚订单自动处理任务开始执行...");

        try {
            if (MapUtil.isNotEmpty(jobDataMap) && jobDataMap.containsKey("parameter")) {
                String parameter = jobDataMap.getString("parameter");
                if (parameter != null) {
                    String[] parameters = parameter.split(",");
                    shopBaseAPI.orderScheduledTask(parameters);
                    log.info("商诚订单自动处理完成，参数：{}", Arrays.toString(parameters));
                } else {
                    log.warn("任务参数 'parameter' 的值为空，跳过任务执行。");
                }
            } else {
                log.warn("任务参数 'parameter' 未找到，跳过任务执行。");
            }
        } catch (Exception e) {
            log.error("商诚订单自动处理任务执行失败：", e);
            throw new JobExecutionException("商诚订单自动处理任务失败", e);
        } finally {
            log.info("商诚订单自动处理任务结束。");
        }
    }
}
