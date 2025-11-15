package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventorySalesOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 销售订单
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
public interface ICmInventorySalesOrderService extends IService<CmInventorySalesOrder> {

    void add(CmInventorySalesOrder cmInventorySalesOrder);

}
