package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import dm.jdbc.util.StringUtil;
import org.jeecg.inventory.entity.CmInventoryOrder;
import org.jeecg.inventory.entity.CmInventoryOrderItem;
import org.jeecg.inventory.entity.CmInventoryProcurementPlanItem;
import org.jeecg.inventory.mapper.CmInventoryOrderMapper;
import org.jeecg.inventory.service.ICmInventoryOrderItemService;
import org.jeecg.inventory.service.ICmInventoryOrderService;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanItemService;
import org.jeecg.inventory.util.ListUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description: 采购订单
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
@Service
public class CmInventoryOrderServiceImpl extends ServiceImpl<CmInventoryOrderMapper, CmInventoryOrder> implements ICmInventoryOrderService {


    @Autowired
    private ICmInventoryProcurementPlanItemService cmInventoryProcurementPlanItemService;

    @Autowired
    private ICmInventoryOrderItemService cmInventoryOrderItemService;

    @Override
    @Transactional
    public void add(CmInventoryOrder cmInventoryOrder) {

        if(StringUtil.isEmpty(cmInventoryOrder.getOrderStatus())){
            cmInventoryOrder.setOrderStatus("1");
        }

        save(cmInventoryOrder);
        if(StringUtil.isNotEmpty(cmInventoryOrder.getPlanId())){
            List<CmInventoryProcurementPlanItem> list = cmInventoryProcurementPlanItemService.list(new QueryWrapper<CmInventoryProcurementPlanItem>().lambda().eq(CmInventoryProcurementPlanItem::getPlanId, cmInventoryOrder.getPlanId()));
            List<CmInventoryOrderItem> convert = ListUtil.convert(list, CmInventoryOrderItem.class);
            convert.forEach(e ->{
                e.setOrderId(cmInventoryOrder.getId());
            });
            cmInventoryOrderItemService.saveBatch(convert);
        }



    }

    @Override
    public void delete(String id) {
        long count = cmInventoryOrderItemService.count(new QueryWrapper<CmInventoryOrderItem>().lambda().eq(CmInventoryOrderItem::getOrderId, id));
        if(count > 0){
            throw new RuntimeException("订单已生成明细，无法删除");
        }
        removeById(id);
    }
}
