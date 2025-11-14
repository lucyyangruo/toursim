package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryDeviceType;
import org.jeecg.inventory.mapper.CmInventoryDeviceTypeMapper;
import org.jeecg.inventory.service.ICmInventoryDeviceTypeService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_inventory_device_type
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventoryDeviceTypeServiceImpl extends ServiceImpl<CmInventoryDeviceTypeMapper, CmInventoryDeviceType> implements ICmInventoryDeviceTypeService {

    /**
     * 设备类型列表
     */
    @Override
    public IPage<CmInventoryDeviceType> getPage(Page<CmInventoryDeviceType> page, CmInventoryDeviceType cmInventoryDeviceType) {
        return baseMapper.getPage(page, cmInventoryDeviceType);
    }
}
