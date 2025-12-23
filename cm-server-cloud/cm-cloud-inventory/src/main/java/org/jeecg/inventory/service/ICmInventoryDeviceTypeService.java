package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.inventory.entity.CmInventoryDeviceType;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_device_type
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface ICmInventoryDeviceTypeService extends IService<CmInventoryDeviceType> {

    /**
     * 设备类型列表
     */
    IPage<CmInventoryDeviceType> getPage(Page<CmInventoryDeviceType> page, CmInventoryDeviceType cmInventoryDeviceType);

    Result<String> add(CmInventoryDeviceType cmInventoryDeviceType);

    Result<String> update(CmInventoryDeviceType cmInventoryDeviceType);
}
