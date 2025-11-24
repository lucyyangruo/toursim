package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.inventory.entity.CmInventoryInventory;
import org.jeecg.inventory.entity.CmInventorySalesReturnOrder;
import org.jeecg.inventory.entity.CmInventorySalesReturnOrderItem;
import org.jeecg.inventory.mapper.CmInventorySalesReturnOrderMapper;
import org.jeecg.inventory.service.ICmInventoryInventoryService;
import org.jeecg.inventory.service.ICmInventorySalesReturnOrderItemService;
import org.jeecg.inventory.service.ICmInventorySalesReturnOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @Description: cm_inventory_sales_return_order
 * @Author: jeecg-boot
 * @Date:   2025-11-13
 * @Version: V1.0
 */
@Service
public class CmInventorySalesReturnOrderServiceImpl extends ServiceImpl<CmInventorySalesReturnOrderMapper, CmInventorySalesReturnOrder> implements ICmInventorySalesReturnOrderService {

    @Autowired
    private ICmInventorySalesReturnOrderItemService cmInventorySalesReturnOrderItemService;

    @Autowired
    private ICmInventoryInventoryService cmInventoryInventoryService;


    @Override
    @Transactional
    public void add(CmInventorySalesReturnOrder cmInventorySalesReturnOrder) {
//        if(Objects.equals(cmInventorySalesReturnOrder.getStatus(), "2")&&Objects.equals(cmInventorySalesReturnOrder.getType(), "1")){
//            cmInventorySalesReturnOrder.getItems().forEach(e ->{
//                CmInventoryInventory one = cmInventoryInventoryService.getOne(new QueryWrapper<CmInventoryInventory>().lambda().eq(CmInventoryInventory::getWarehouseId, e.getWarehouseId()).eq(CmInventoryInventory::getProductId, e.getProductId()));
//                one.setQuantity(one.getQuantity()+e.getReturnQuantity());
//                cmInventoryInventoryService.updateById(one);
//            });
//        }
        cmInventorySalesReturnOrderItemService.saveBatch(cmInventorySalesReturnOrder.getItems());
        this.save(cmInventorySalesReturnOrder);
    }

    @Override
    @Transactional
    public void returnProduct(CmInventorySalesReturnOrder cmInventorySalesReturnOrder) {

        if(!Objects.equals(cmInventorySalesReturnOrder.getStatus(), "2")){
            throw new RuntimeException("该订单不是退货状态");
        }

        List<CmInventorySalesReturnOrderItem> items = cmInventorySalesReturnOrderItemService.list(new QueryWrapper<CmInventorySalesReturnOrderItem>().lambda().eq(CmInventorySalesReturnOrderItem::getReturnOrderId, cmInventorySalesReturnOrder.getId()));
        items.forEach(e -> {
            CmInventoryInventory inventory = cmInventoryInventoryService.getOne(new QueryWrapper<CmInventoryInventory>().lambda().eq(CmInventoryInventory::getOrderId, e.getProcurementOrderId()).eq(CmInventoryInventory::getProductId, e.getProductId()));
            inventory.setQuantity(inventory.getQuantity() + e.getReturnQuantity());
            cmInventoryInventoryService.updateById(inventory);
        });
    }
}
