package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryInventory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.inventory.params.CmInventoryInventoryParam;

/**
 * @Description: 库存
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
public interface CmInventoryInventoryMapper extends BaseMapper<CmInventoryInventory> {

    /**
     * 分页查询
     */
    IPage<CmInventoryInventoryParam> getPage(@Param("page") Page<CmInventoryInventoryParam> page, @Param("inventory") CmInventoryInventoryParam cmInventoryInventory);
}
