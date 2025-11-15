package org.jeecg.inventory.service.impl;

import org.jeecg.inventory.entity.CmInventoryInventory;
import org.jeecg.inventory.entity.CmInventoryReceiptItem;
import org.jeecg.inventory.mapper.CmInventoryReceiptItemMapper;
import org.jeecg.inventory.service.ICmInventoryInventoryService;
import org.jeecg.inventory.service.ICmInventoryReceiptItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: cm_inventory_receipt_item
 * @Author: jeecg-boot
 * @Date:   2025-11-14
 * @Version: V1.0
 */
@Service
public class CmInventoryReceiptItemServiceImpl extends ServiceImpl<CmInventoryReceiptItemMapper, CmInventoryReceiptItem> implements ICmInventoryReceiptItemService {


    @Autowired
    private ICmInventoryInventoryService cmInventoryInventoryService;

    @Override
    @Transactional
    public void warehousing(CmInventoryReceiptItem cmInventoryReceiptItem) {
        CmInventoryInventory inventory = new CmInventoryInventory();
        BeanUtils.copyProperties(cmInventoryReceiptItem,inventory);
        inventory.setId(null);
        cmInventoryInventoryService.save(inventory);

        cmInventoryReceiptItem.setIsWarehousing("1");
        updateById(cmInventoryReceiptItem);
    }
}
