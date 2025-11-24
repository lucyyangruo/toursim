package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.inventory.entity.CmInventoryOrderItem;
import org.jeecg.inventory.entity.CmInventoryReceipt;
import org.jeecg.inventory.entity.CmInventoryReceiptItem;
import org.jeecg.inventory.mapper.CmInventoryReceiptMapper;
import org.jeecg.inventory.service.ICmInventoryOrderItemService;
import org.jeecg.inventory.service.ICmInventoryReceiptItemService;
import org.jeecg.inventory.service.ICmInventoryReceiptService;
import org.jeecg.inventory.util.ListUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description: cm_inventory_receipt
 * @Author: jeecg-boot
 * @Date:   2025-11-14
 * @Version: V1.0
 */
@Service
public class CmInventoryReceiptServiceImpl extends ServiceImpl<CmInventoryReceiptMapper, CmInventoryReceipt> implements ICmInventoryReceiptService {


    @Autowired
    private ICmInventoryReceiptItemService cmInventoryReceiptItemService;

    @Autowired
    private ICmInventoryOrderItemService cmInventoryOrderItemService;

    @Override
    @Transactional
    public void add(CmInventoryReceipt cmInventoryReceipt) {

        save(cmInventoryReceipt);

        List<CmInventoryOrderItem> orderItems = cmInventoryOrderItemService.list(new QueryWrapper<CmInventoryOrderItem>().lambda().eq(CmInventoryOrderItem::getOrderId, cmInventoryReceipt.getOrderId()));

        List<CmInventoryReceiptItem> convert = ListUtil.convert(orderItems, CmInventoryReceiptItem.class);

        convert.forEach(e ->{
            e.setReceiptId(cmInventoryReceipt.getId());
            e.setOrderId(cmInventoryReceipt.getOrderId());
            e.setWarehouseId(cmInventoryReceipt.getWarehouseId());
            e.setIsWarehousing("0");
        });

        cmInventoryReceiptItemService.saveBatch(convert);

    }

    @Override
    public void delete(String id) {
        long count = cmInventoryReceiptItemService.count(new QueryWrapper<CmInventoryReceiptItem>().lambda().eq(CmInventoryReceiptItem::getReceiptId, id));
        if(count > 0){
            throw new RuntimeException("该入库单存在入库明细，无法删除");
        }else {
            removeById(id);
        }

    }
}
