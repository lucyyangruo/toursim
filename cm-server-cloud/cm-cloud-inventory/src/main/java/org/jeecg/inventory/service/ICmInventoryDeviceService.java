package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.inventory.entity.CmInventoryDevice;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_device
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface ICmInventoryDeviceService extends IService<CmInventoryDevice> {

    /**
     * 设备列表
     */
    IPage<CmInventoryDevice> getPage(Page<CmInventoryDevice> page, CmInventoryDevice cmInventoryDevice);

    /**
     * 新增
     */
    Result<String> add(CmInventoryDevice cmInventoryDevice);

    Result<String> update(CmInventoryDevice cmInventoryDevice);
}
