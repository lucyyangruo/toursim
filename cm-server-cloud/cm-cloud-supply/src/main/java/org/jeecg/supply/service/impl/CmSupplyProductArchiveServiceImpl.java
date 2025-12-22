package org.jeecg.supply.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.supply.entity.CmSupplyProductArchive;
import org.jeecg.supply.mapper.CmSupplyProductArchiveMapper;
import org.jeecg.supply.params.CmSupplyProductArchiveParam;
import org.jeecg.supply.service.ICmSupplyProductArchiveService;
import org.springframework.stereotype.Service;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
@Service
public class CmSupplyProductArchiveServiceImpl extends ServiceImpl<CmSupplyProductArchiveMapper, CmSupplyProductArchive> implements ICmSupplyProductArchiveService {

    /**
     * 获取列表
     */
    @Override
    public IPage<CmSupplyProductArchiveParam> getPage(Page<CmSupplyProductArchive> page, CmSupplyProductArchive cmSupplyProductArchive) {
        return this.baseMapper.getPage(page, cmSupplyProductArchive);
    }

}
