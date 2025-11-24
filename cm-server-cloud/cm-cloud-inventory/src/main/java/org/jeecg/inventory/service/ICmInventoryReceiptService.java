package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventoryReceipt;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_receipt
 * @Author: jeecg-boot
 * @Date:   2025-11-14
 * @Version: V1.0
 */
public interface ICmInventoryReceiptService extends IService<CmInventoryReceipt> {

    void add(CmInventoryReceipt cmInventoryReceipt);

    void delete(String id);
}
