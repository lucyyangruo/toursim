package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventoryProcurementPlan;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_procurement_plan
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
public interface ICmInventoryProcurementPlanService extends IService<CmInventoryProcurementPlan> {

    void delete(String id);
}
