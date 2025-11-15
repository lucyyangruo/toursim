package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventoryReceiptItem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_receipt_item
 * @Author: jeecg-boot
 * @Date:   2025-11-14
 * @Version: V1.0
 */
public interface ICmInventoryReceiptItemService extends IService<CmInventoryReceiptItem> {

    void warehousing(CmInventoryReceiptItem cmInventoryReceiptItem);
}
