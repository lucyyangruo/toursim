package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryWarehouse;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 仓库信息
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
public interface CmInventoryWarehouseMapper extends BaseMapper<CmInventoryWarehouse> {

    /**
     * 分页查询
     */
    IPage<CmInventoryWarehouse> getPage(@Param("page") Page<CmInventoryWarehouse> page, @Param("warehouse") CmInventoryWarehouse cmInventoryWarehouse);
}
