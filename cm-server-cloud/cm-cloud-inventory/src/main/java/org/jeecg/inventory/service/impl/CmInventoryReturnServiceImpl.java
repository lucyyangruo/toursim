package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.checkerframework.checker.units.qual.A;
import org.jeecg.inventory.entity.CmInventoryInventory;
import org.jeecg.inventory.entity.CmInventoryReturn;
import org.jeecg.inventory.entity.CmInventoryReturnItem;
import org.jeecg.inventory.mapper.CmInventoryReturnMapper;
import org.jeecg.inventory.service.ICmInventoryInventoryService;
import org.jeecg.inventory.service.ICmInventoryReturnItemService;
import org.jeecg.inventory.service.ICmInventoryReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description: cm_inventory_return
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
@Service
public class CmInventoryReturnServiceImpl extends ServiceImpl<CmInventoryReturnMapper, CmInventoryReturn> implements ICmInventoryReturnService {

    @Autowired
    private ICmInventoryReturnItemService cmInventoryReturnItemService;

    @Autowired
    private ICmInventoryInventoryService cmInventoryInventoryService;

    @Override
    public void delete(String id) {

        long count = cmInventoryReturnItemService.count(new QueryWrapper<CmInventoryReturnItem>().lambda().eq(CmInventoryReturnItem::getReturnId, id));
        if(count > 0){
            throw new RuntimeException("该退货单存在退货明细，无法删除");
        }
        removeById(id);

    }

    @Override
    @Transactional
    public void outbound(CmInventoryReturn cmInventoryReturn) {

        List<CmInventoryReturnItem> items = cmInventoryReturnItemService.list(new QueryWrapper<CmInventoryReturnItem>().lambda().eq(CmInventoryReturnItem::getReturnId, cmInventoryReturn.getId()));
        items.forEach( e->{
            CmInventoryInventory inventory = cmInventoryInventoryService.getOne(new QueryWrapper<CmInventoryInventory>().lambda().eq(CmInventoryInventory::getOrderId, cmInventoryReturn.getOrderId())
                    .eq(CmInventoryInventory::getWarehouseId, e.getWarehouseId())
                    .eq(CmInventoryInventory::getProductId, e.getProductId()));
            inventory.setQuantity(inventory.getQuantity() - e.getQuantity());
            cmInventoryInventoryService.updateById(inventory);
        });
    }
}
