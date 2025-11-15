package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.inventory.entity.CmInventoryInventory;
import org.jeecg.inventory.entity.CmInventorySalesOrder;
import org.jeecg.inventory.mapper.CmInventorySalesOrderMapper;
import org.jeecg.inventory.service.ICmInventoryInventoryService;
import org.jeecg.inventory.service.ICmInventorySalesOrderService;
import org.jeecg.inventory.service.ICmInventoryWarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 销售订单
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Service
public class CmInventorySalesOrderServiceImpl extends ServiceImpl<CmInventorySalesOrderMapper, CmInventorySalesOrder> implements ICmInventorySalesOrderService {

    @Autowired
    private CmInventorySalesOrderItemServiceImpl cmInventorySalesOrderItemService;

    @Autowired
    private ICmInventoryInventoryService cmInventoryInventoryService;

    @Override
    @Transactional
    public void add(CmInventorySalesOrder cmInventorySalesOrder) {

        cmInventorySalesOrder.getItems().forEach(e ->{
            CmInventoryInventory one = cmInventoryInventoryService.getOne(new QueryWrapper<CmInventoryInventory>().lambda().eq(CmInventoryInventory::getProductId, e.getProductId()).eq(CmInventoryInventory::getWarehouseId, e.getWarehouseId()));
            if(one.getQuantity() < e.getQuantity()){
                throw new RuntimeException("库存不足");
            }
            one.setQuantity(one.getQuantity() - e.getQuantity());
            cmInventoryInventoryService.updateById(one);
        });

        cmInventorySalesOrderItemService.saveBatch(cmInventorySalesOrder.getItems());
        this.save(cmInventorySalesOrder);
    }
}
