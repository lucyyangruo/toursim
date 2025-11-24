package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.inventory.entity.CmInventoryProcurementPlan;
import org.jeecg.inventory.entity.CmInventoryProcurementPlanItem;
import org.jeecg.inventory.mapper.CmInventoryProcurementPlanMapper;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanItemService;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_inventory_procurement_plan
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
@Service
public class CmInventoryProcurementPlanServiceImpl extends ServiceImpl<CmInventoryProcurementPlanMapper, CmInventoryProcurementPlan> implements ICmInventoryProcurementPlanService {


    @Autowired
    private ICmInventoryProcurementPlanItemService cmInventoryProcurementPlanItemService;

    @Override
    public void delete(String id) {
        long count = cmInventoryProcurementPlanItemService.count(new QueryWrapper<CmInventoryProcurementPlanItem>().lambda().eq(CmInventoryProcurementPlanItem::getPlanId, id));
        if(count > 0) {
            throw new RuntimeException("请先删除采购计划明细");
        }
        removeById(id);
    }
}
