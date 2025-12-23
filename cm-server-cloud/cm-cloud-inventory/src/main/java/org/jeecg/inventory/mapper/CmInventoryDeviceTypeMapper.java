package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryDeviceType;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_inventory_device_type
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface CmInventoryDeviceTypeMapper extends BaseMapper<CmInventoryDeviceType> {

    /**
     * 设备类型列表
     */
    IPage<CmInventoryDeviceType> getPage(@Param("page") Page<CmInventoryDeviceType> page, @Param("deviceType") CmInventoryDeviceType cmInventoryDeviceType);
}
