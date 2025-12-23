package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.inventory.entity.CmInventorySupplier;
import org.jeecg.inventory.mapper.CmInventorySupplierMapper;
import org.jeecg.inventory.service.ICmInventorySupplierService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: cm_inventory_supplier
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventorySupplierServiceImpl extends ServiceImpl<CmInventorySupplierMapper, CmInventorySupplier> implements ICmInventorySupplierService {

    @Override
    public IPage<CmInventorySupplier> getPage(Page<CmInventorySupplier> page, CmInventorySupplier cmInventorySupplier) {
        return baseMapper.getPage(page, cmInventorySupplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> add(CmInventorySupplier cmInventorySupplier) {
        String creditCode = cmInventorySupplier.getCreditCode();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = exists(
                new LambdaQueryWrapper<CmInventorySupplier>()
                        .eq(CmInventorySupplier::getCreditCode, creditCode)
                        .eq(CmInventorySupplier::getCreateBy, user.getUsername())
        );
        if (exists) {
            return Result.error("供应商已存在");
        } else {
            save(cmInventorySupplier);
            return Result.ok("添加成功");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmInventorySupplier cmInventorySupplier) {
        String creditCode = cmInventorySupplier.getCreditCode();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String id = cmInventorySupplier.getId();
        boolean exists = exists(
                new LambdaQueryWrapper<CmInventorySupplier>()
                        .eq(CmInventorySupplier::getCreditCode, creditCode)
                        .eq(CmInventorySupplier::getCreateBy, user.getUsername())
                        .ne(CmInventorySupplier::getId, id)
        );
        if (exists) {
            return Result.error("供应商已存在");
        } else {
            updateById(cmInventorySupplier);
            return Result.ok("编辑成功");
        }
    }
}
