package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryProcurementPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_inventory_procurement_plan
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
public interface CmInventoryProcurementPlanMapper extends BaseMapper<CmInventoryProcurementPlan> {

    IPage<CmInventoryProcurementPlan> getPage(
            @Param("page") Page<CmInventoryProcurementPlan> page,
            @Param("plan") CmInventoryProcurementPlan cmInventoryProcurementPlan
    );
}
