package org.jeecg.inventory.service;

import org.jeecg.inventory.entity.CmInventoryReturn;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_inventory_return
 * @Author: jeecg-boot
 * @Date:   2025-11-15
 * @Version: V1.0
 */
public interface ICmInventoryReturnService extends IService<CmInventoryReturn> {

    void delete(String id);

    void outbound(CmInventoryReturn cmInventoryReturn);
}
