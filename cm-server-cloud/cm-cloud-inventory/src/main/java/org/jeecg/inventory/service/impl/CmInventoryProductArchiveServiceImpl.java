package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import org.jeecg.inventory.mapper.CmInventoryProductArchiveMapper;
import org.jeecg.inventory.params.CmInventoryProductArchiveParam;
import org.jeecg.inventory.service.ICmInventoryProductArchiveService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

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

}
