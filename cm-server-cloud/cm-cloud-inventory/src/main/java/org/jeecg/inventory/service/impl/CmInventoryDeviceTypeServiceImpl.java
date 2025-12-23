package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.inventory.entity.CmInventoryDeviceType;
import org.jeecg.inventory.mapper.CmInventoryDeviceTypeMapper;
import org.jeecg.inventory.service.ICmInventoryDeviceTypeService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: cm_inventory_device_type
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventoryDeviceTypeServiceImpl extends ServiceImpl<CmInventoryDeviceTypeMapper, CmInventoryDeviceType> implements ICmInventoryDeviceTypeService {

    /**
     * 设备类型列表
     */
    @Override
    public IPage<CmInventoryDeviceType> getPage(Page<CmInventoryDeviceType> page, CmInventoryDeviceType cmInventoryDeviceType) {
        return baseMapper.getPage(page, cmInventoryDeviceType);
    }

    /**
     * 新增
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> add(CmInventoryDeviceType cmInventoryDeviceType) {
        String type = cmInventoryDeviceType.getType();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryDeviceType>()
                        .eq(CmInventoryDeviceType::getType, type)
                        .eq(CmInventoryDeviceType::getCreateBy, user.getUsername())
        );
        if (exists) {
            return Result.error("设备类型已存在！");
        }
        save(cmInventoryDeviceType);
        return Result.OK("添加成功！");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmInventoryDeviceType cmInventoryDeviceType) {
        String id = cmInventoryDeviceType.getId();
        String type = cmInventoryDeviceType.getType();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryDeviceType>()
                        .eq(CmInventoryDeviceType::getType, type)
                        .eq(CmInventoryDeviceType::getCreateBy, user.getUsername())
                        .ne(CmInventoryDeviceType::getId, id)
        );
        if (exists) {
            return Result.error("设备类型已存在！");
        } else {
            updateById(cmInventoryDeviceType);
            return Result.OK("编辑成功！");
        }
    }
}
