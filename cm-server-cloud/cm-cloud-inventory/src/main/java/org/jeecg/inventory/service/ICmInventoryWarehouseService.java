package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.inventory.entity.CmInventoryWarehouse;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 仓库信息
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
public interface ICmInventoryWarehouseService extends IService<CmInventoryWarehouse> {

    /**
     * 分页查询
     */
    IPage<CmInventoryWarehouse> getPage(Page<CmInventoryWarehouse> page, CmInventoryWarehouse cmInventoryWarehouse);

    /**
     * 新增
     *
     * @return
     */
    Result<String> saveWarehouse(CmInventoryWarehouse cmInventoryWarehouse);

    /**
     * 编辑
     */
    Result<String> updateWarehouseById(CmInventoryWarehouse cmInventoryWarehouse);
}
