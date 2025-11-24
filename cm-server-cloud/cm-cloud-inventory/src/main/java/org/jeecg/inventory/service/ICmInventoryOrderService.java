package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventoryOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 采购订单
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
public interface ICmInventoryOrderService extends IService<CmInventoryOrder> {

    void add(CmInventoryOrder cmInventoryOrder);

    void delete(String id);
}
