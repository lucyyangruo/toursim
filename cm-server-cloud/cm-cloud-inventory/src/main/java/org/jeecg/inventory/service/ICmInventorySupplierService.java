package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.inventory.entity.CmInventorySupplier;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_supplier
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface ICmInventorySupplierService extends IService<CmInventorySupplier> {

    IPage<CmInventorySupplier> getPage(Page<CmInventorySupplier> page, CmInventorySupplier cmInventorySupplier);

    Result<String> add(CmInventorySupplier cmInventorySupplier);

    Result<String> update(CmInventorySupplier cmInventorySupplier);
}
