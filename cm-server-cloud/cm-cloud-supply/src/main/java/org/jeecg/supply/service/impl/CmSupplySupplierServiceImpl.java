package org.jeecg.supply.service.impl;

import org.jeecg.supply.entity.CmSupplySupplier;
import org.jeecg.supply.mapper.CmSupplySupplierMapper;
import org.jeecg.supply.service.ICmSupplySupplierService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;

/**
 * @Description: cm_supply_supplier
 * @Author: jeecg-boot
 * @Date:   2025-11-24
 * @Version: V1.0
 */
@Service
public class CmSupplySupplierServiceImpl extends ServiceImpl<CmSupplySupplierMapper, CmSupplySupplier> implements ICmSupplySupplierService {

    @Override
    public void approve(CmSupplySupplier cmSupplySupplier) {

        CmSupplySupplier byId = getById(cmSupplySupplier.getId());
        byId.setStatus(cmSupplySupplier.getStatus());
        byId.setReviewRemark(cmSupplySupplier.getReviewRemark());
        byId.setReviewTime(new Date());
        updateById(byId);
    }
}
