package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.inventory.entity.CmInventoryProcurementPlan;
import org.jeecg.inventory.entity.CmInventoryProcurementPlanItem;
import org.jeecg.inventory.mapper.CmInventoryProcurementPlanMapper;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanItemService;
import org.jeecg.inventory.service.ICmInventoryProcurementPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: cm_inventory_procurement_plan
 * @Author: jeecg-boot
 * @Date:   2025-11-06
 * @Version: V1.0
 */
@Service
public class CmInventoryProcurementPlanServiceImpl extends ServiceImpl<CmInventoryProcurementPlanMapper, CmInventoryProcurementPlan> implements ICmInventoryProcurementPlanService {


    @Autowired
    private ICmInventoryProcurementPlanItemService cmInventoryProcurementPlanItemService;

    @Override
    public void delete(String id) {
        long count = cmInventoryProcurementPlanItemService.count(new QueryWrapper<CmInventoryProcurementPlanItem>().lambda().eq(CmInventoryProcurementPlanItem::getPlanId, id));
        if(count > 0) {
            throw new RuntimeException("请先删除采购计划明细");
        }
        removeById(id);
    }

    @Override
    public IPage<CmInventoryProcurementPlan> getPage(Page<CmInventoryProcurementPlan> page, CmInventoryProcurementPlan cmInventoryProcurementPlan) {
        return baseMapper.getPage(page, cmInventoryProcurementPlan);
    }

    /**
     * 添加
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> add(CmInventoryProcurementPlan cmInventoryProcurementPlan) {
        String planCode = cmInventoryProcurementPlan.getPlanCode();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryProcurementPlan>()
                        .eq(CmInventoryProcurementPlan::getPlanCode, planCode)
                        .eq(CmInventoryProcurementPlan::getCreateBy, user.getUsername())
        );
        if (exists) {
            return Result.error("采购计划编号已存在");
        } else {
            this.save(cmInventoryProcurementPlan);
            return Result.ok("添加成功！");
        }
    }

    /**
     * 修改
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmInventoryProcurementPlan cmInventoryProcurementPlan) {
        String planCode = cmInventoryProcurementPlan.getPlanCode();
        String id = cmInventoryProcurementPlan.getId();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = exists(
                new LambdaQueryWrapper<CmInventoryProcurementPlan>()
                        .eq(CmInventoryProcurementPlan::getPlanCode, planCode)
                        .eq(CmInventoryProcurementPlan::getCreateBy, user.getUsername())
                        .ne(CmInventoryProcurementPlan::getId, id)
        );
        if (exists) {
            return Result.error("采购计划编号已存在");
        } else {
            this.updateById(cmInventoryProcurementPlan);
            return Result.ok("修改成功！");
        }
    }
}
