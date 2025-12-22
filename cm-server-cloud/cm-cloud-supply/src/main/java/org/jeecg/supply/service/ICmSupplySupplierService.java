package org.jeecg.supply.service;

import org.jeecg.supply.entity.CmSupplySupplier;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_supply_supplier
 * @Author: jeecg-boot
 * @Date:   2025-11-24
 * @Version: V1.0
 */
public interface ICmSupplySupplierService extends IService<CmSupplySupplier> {

    void approve(CmSupplySupplier cmSupplySupplier);
}
