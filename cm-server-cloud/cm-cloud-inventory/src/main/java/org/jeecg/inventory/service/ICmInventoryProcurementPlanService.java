package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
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

    IPage<CmInventoryProcurementPlan> getPage(Page<CmInventoryProcurementPlan> page, CmInventoryProcurementPlan cmInventoryProcurementPlan);

    Result<String> add(CmInventoryProcurementPlan cmInventoryProcurementPlan);

    Result<String> update(CmInventoryProcurementPlan cmInventoryProcurementPlan);
}
