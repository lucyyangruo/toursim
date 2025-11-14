package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryInventory;
import org.jeecg.inventory.mapper.CmInventoryInventoryMapper;
import org.jeecg.inventory.params.CmInventoryInventoryParam;
import org.jeecg.inventory.service.ICmInventoryInventoryService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 库存
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Service
public class CmInventoryInventoryServiceImpl extends ServiceImpl<CmInventoryInventoryMapper, CmInventoryInventory> implements ICmInventoryInventoryService {

    /**
     * 分页查询
     */
    @Override
    public IPage<CmInventoryInventoryParam> getPage(Page<CmInventoryInventoryParam> page, CmInventoryInventoryParam cmInventoryInventory) {
        return this.baseMapper.getPage(page, cmInventoryInventory);
    }

}
