package org.jeecg.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryAgreement;
import org.jeecg.inventory.mapper.CmInventoryAgreementMapper;
import org.jeecg.inventory.params.CmInventoryAgreementParam;
import org.jeecg.inventory.service.ICmInventoryAgreementService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_inventory_agreement
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
@Service
public class CmInventoryAgreementServiceImpl extends ServiceImpl<CmInventoryAgreementMapper, CmInventoryAgreement> implements ICmInventoryAgreementService {

    /**
     * 分页查询
     */
    @Override
    public IPage<CmInventoryAgreementParam> getPage(Page<CmInventoryAgreement> page, CmInventoryAgreementParam cmInventoryAgreement) {
        return baseMapper.getPage(page, cmInventoryAgreement);
    }
}
