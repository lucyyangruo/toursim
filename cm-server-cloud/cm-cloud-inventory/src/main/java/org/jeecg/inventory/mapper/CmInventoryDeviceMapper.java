package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryDevice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_inventory_device
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface CmInventoryDeviceMapper extends BaseMapper<CmInventoryDevice> {

    /**
     * 设备列表
     */
    IPage<CmInventoryDevice> getPage(@Param("page") Page<CmInventoryDevice> page, @Param("device") CmInventoryDevice cmInventoryDevice);

}
