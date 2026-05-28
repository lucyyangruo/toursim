package org.jeecg.b2b.collective.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.catalog.mapper.CmB2bPlatformCatalogMapper;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveTriggerConfig;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveTriggerConfigMapper;
import org.jeecg.b2b.collective.service.ICmB2bCollectiveOrderService;
import org.jeecg.b2b.store.entity.CmB2bStoreOrderItem;
import org.jeecg.b2b.store.mapper.CmB2bStoreOrderItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class CollectiveTriggerJob {

    @Autowired
    private ICmB2bCollectiveOrderService collectiveOrderService;
    @Autowired
    private CmB2bCollectiveTriggerConfigMapper triggerConfigMapper;
    @Autowired
    private CmB2bStoreOrderItemMapper storeOrderItemMapper;

    @Scheduled(cron = "0 0 * * * ?")  // 每小时整点
    public void execute() {
        log.info("CollectiveTriggerJob start");
        try {
            // 1. Check if any active config exists
            QueryWrapper<CmB2bCollectiveTriggerConfig> configQw = new QueryWrapper<>();
            configQw.eq("is_active", 1);
            List<CmB2bCollectiveTriggerConfig> configs = triggerConfigMapper.selectList(configQw);
            if (configs == null || configs.isEmpty()) {
                log.info("CollectiveTriggerJob: 无启用的触发配置，跳过");
                return;
            }

            // 2. Find all pending paid store order items (status=1, no collective_item_id yet)
            //    Get distinct catalogIds
            QueryWrapper<CmB2bStoreOrderItem> itemQw = new QueryWrapper<>();
            itemQw.isNull("collective_item_id");
            List<CmB2bStoreOrderItem> pendingItems = storeOrderItemMapper.selectList(itemQw);
            if (pendingItems == null || pendingItems.isEmpty()) {
                log.info("CollectiveTriggerJob: 无待集采明细，跳过");
                return;
            }

            // 3. Get distinct catalogIds from pending items
            Set<String> catalogIds = pendingItems.stream()
                    .map(CmB2bStoreOrderItem::getCatalogId)
                    .filter(id -> id != null && !id.isEmpty())
                    .collect(Collectors.toSet());

            // 4. For each catalogId, trigger checkAndAutoTrigger
            for (String catalogId : catalogIds) {
                try {
                    collectiveOrderService.checkAndAutoTrigger(catalogId);
                } catch (Exception e) {
                    log.error("CollectiveTriggerJob: catalogId={} 自动触发异常: {}", catalogId, e.getMessage(), e);
                }
            }
            log.info("CollectiveTriggerJob done, checked {} catalogs", catalogIds.size());
        } catch (Exception e) {
            log.error("CollectiveTriggerJob execute error: {}", e.getMessage(), e);
        }
    }
}
