package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.inventory.entity.CmInventoryDevice;
import org.jeecg.inventory.mapper.CmInventoryDeviceMapper;
import org.jeecg.inventory.service.ICmInventoryDeviceService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: cm_inventory_device
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventoryDeviceServiceImpl extends ServiceImpl<CmInventoryDeviceMapper, CmInventoryDevice> implements ICmInventoryDeviceService {

    /**
     * 设备列表
     */
    @Override
    public IPage<CmInventoryDevice> getPage(Page<CmInventoryDevice> page, CmInventoryDevice cmInventoryDevice) {
        return this.baseMapper.getPage(page, cmInventoryDevice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> add(CmInventoryDevice cmInventoryDevice) {
        String name = cmInventoryDevice.getName();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryDevice>()
                        .eq(CmInventoryDevice::getName, name)
                        .eq(CmInventoryDevice::getCreateBy, user.getUsername())
        );
        if (exists) {
            return Result.error("设备名称已存在！");
        }
        save(cmInventoryDevice);
        return Result.OK("添加成功！");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)

    public Result<String> update(CmInventoryDevice cmInventoryDevice) {
        String name = cmInventoryDevice.getName();
        String id = cmInventoryDevice.getId();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryDevice>()
                        .eq(CmInventoryDevice::getName, name)
                        .eq(CmInventoryDevice::getCreateBy, user.getUsername())
                        .ne(CmInventoryDevice::getId, id)
        );
        if (exists) {
            return Result.error("设备名称已存在！");
        }
        updateById(cmInventoryDevice);
        return Result.OK("编辑成功！");
    }

}
