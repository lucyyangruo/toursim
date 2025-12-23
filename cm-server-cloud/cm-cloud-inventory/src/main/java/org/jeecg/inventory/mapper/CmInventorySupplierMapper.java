package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventorySupplier;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_inventory_supplier
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface CmInventorySupplierMapper extends BaseMapper<CmInventorySupplier> {

    IPage<CmInventorySupplier> getPage(@Param("page") Page<CmInventorySupplier> page, @Param("supplier") CmInventorySupplier cmInventorySupplier);
}
