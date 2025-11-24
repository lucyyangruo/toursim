package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventorySalesReturnOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_sales_return_order
 * @Author: jeecg-boot
 * @Date:   2025-11-13
 * @Version: V1.0
 */
public interface ICmInventorySalesReturnOrderService extends IService<CmInventorySalesReturnOrder> {

    void add(CmInventorySalesReturnOrder cmInventorySalesReturnOrder);

    void returnProduct(CmInventorySalesReturnOrder cmInventorySalesReturnOrder);

}
