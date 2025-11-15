package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.inventory.entity.CmInventoryWarehouse;
import org.jeecg.inventory.mapper.CmInventoryWarehouseMapper;
import org.jeecg.inventory.service.ICmInventoryWarehouseService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 仓库信息
 * @Author: jeecg-boot
 * @Date:   2025-11-07
 * @Version: V1.0
 */
@Service
public class CmInventoryWarehouseServiceImpl extends ServiceImpl<CmInventoryWarehouseMapper, CmInventoryWarehouse> implements ICmInventoryWarehouseService {

    /**
     * 分页查询
     */
    @Override
    public IPage<CmInventoryWarehouse> getPage(Page<CmInventoryWarehouse> page, CmInventoryWarehouse cmInventoryWarehouse) {
        return this.baseMapper.getPage(page, cmInventoryWarehouse);
    }

    /**
     * 新增
     *
     * @return
     */
    @Override
    public Result<String> saveWarehouse(CmInventoryWarehouse cmInventoryWarehouse) {
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryWarehouse>()
                        .eq(CmInventoryWarehouse::getWarehouseName, cmInventoryWarehouse.getWarehouseName())
                        .eq(CmInventoryWarehouse::getDelFlag, CommonConstant.DEL_FLAG_0)
        );
        if (exists) {
            return Result.error("仓库名称已存在");
        } else {
            this.save(cmInventoryWarehouse);
            return Result.ok("添加成功！");
        }
    }

    /**
     * 编辑
     */
    @Override
    public Result<String> updateWarehouseById(CmInventoryWarehouse cmInventoryWarehouse) {
        boolean exists = this.exists(
                new LambdaQueryWrapper<CmInventoryWarehouse>()
                        .eq(CmInventoryWarehouse::getWarehouseName, cmInventoryWarehouse.getWarehouseName())
                        .ne(CmInventoryWarehouse::getId, cmInventoryWarehouse.getId())
                        .eq(CmInventoryWarehouse::getDelFlag, CommonConstant.DEL_FLAG_0)
        );
        if (exists) {
            return Result.error("仓库名称已存在");
        } else {
            this.updateById(cmInventoryWarehouse);
            return Result.ok("编辑成功！");
        }
    }
}
