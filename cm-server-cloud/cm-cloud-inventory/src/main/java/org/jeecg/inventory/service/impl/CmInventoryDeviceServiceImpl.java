package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryDevice;
import org.jeecg.inventory.mapper.CmInventoryDeviceMapper;
import org.jeecg.inventory.service.ICmInventoryDeviceService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_inventory_device
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventoryDeviceServiceImpl extends ServiceImpl<CmInventoryDeviceMapper, CmInventoryDevice> implements ICmInventoryDeviceService {

    /**
     * 设备列表
     */
    @Override
    public IPage<CmInventoryDevice> getPage(Page<CmInventoryDevice> page, CmInventoryDevice cmInventoryDevice) {
        return this.baseMapper.getPage(page, cmInventoryDevice);
    }

}
