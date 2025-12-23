package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import org.jeecg.inventory.mapper.CmInventoryProductArchiveMapper;
import org.jeecg.inventory.params.CmInventoryProductArchiveParam;
import org.jeecg.inventory.service.ICmInventoryProductArchiveService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
@Service
public class CmInventoryProductArchiveServiceImpl extends ServiceImpl<CmInventoryProductArchiveMapper, CmInventoryProductArchive> implements ICmInventoryProductArchiveService {

    /**
     * 获取列表
     */
    @Override
    public IPage<CmInventoryProductArchiveParam> getPage(Page<CmInventoryProductArchive> page, CmInventoryProductArchive cmInventoryProductArchive) {
        return this.baseMapper.getPage(page, cmInventoryProductArchive);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> add(CmInventoryProductArchive cmInventoryProductArchive) {
        String productName = cmInventoryProductArchive.getProductName();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = exists(
                new LambdaQueryWrapper<CmInventoryProductArchive>()
                        .eq(CmInventoryProductArchive::getProductName, productName)
                        .eq(CmInventoryProductArchive::getCreateBy, user.getUsername())
        );
        if (exists) {
            return Result.error("商品名称已存在");
        }
        save(cmInventoryProductArchive);
        return Result.OK("添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmInventoryProductArchive cmInventoryProductArchive) {
        String productName = cmInventoryProductArchive.getProductName();
        String id = cmInventoryProductArchive.getId();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        boolean exists = exists(
                new LambdaQueryWrapper<CmInventoryProductArchive>()
                        .eq(CmInventoryProductArchive::getProductName, productName)
                        .eq(CmInventoryProductArchive::getCreateBy, user.getUsername())
                        .ne(CmInventoryProductArchive::getId, id)
        );
        if (exists) {
            return Result.error("商品名称已存在");
        }
        updateById(cmInventoryProductArchive);
        return Result.OK("编辑成功");
    }

}
