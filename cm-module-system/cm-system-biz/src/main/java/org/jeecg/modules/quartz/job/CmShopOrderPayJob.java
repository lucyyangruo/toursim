package org.jeecg.modules.quartz.job;

import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.shop.api.IShopBaseAPI;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 订单超时自动取消订单
 */
@Slf4j
public class CmShopOrderPayJob implements Job {

    @Autowired
    private IShopBaseAPI shopBaseAPI;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("订单超时自动取消任务开始执行...");
        try {
            shopBaseAPI.orderCloseTask();
            log.info("订单超时自动取消任务执行完成。");
        } catch (Exception e) {
            log.error("订单超时自动取消任务执行失败：", e);
            throw new JobExecutionException("订单超时自动取消任务失败", e);
        }
    }
}
