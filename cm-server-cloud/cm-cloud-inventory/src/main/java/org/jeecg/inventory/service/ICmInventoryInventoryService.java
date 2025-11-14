package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryInventory;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.inventory.params.CmInventoryInventoryParam;

/**
 * @Description: 库存
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
public interface ICmInventoryInventoryService extends IService<CmInventoryInventory> {

    /**
     * 分页查询
     */
    IPage<CmInventoryInventoryParam> getPage(Page<CmInventoryInventoryParam> page, CmInventoryInventoryParam cmInventoryInventory);
}
