package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.inventory.entity.CmInventoryAgreement;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.inventory.params.CmInventoryAgreementParam;

/**
 * @Description: cm_inventory_agreement
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface ICmInventoryAgreementService extends IService<CmInventoryAgreement> {

    /**
     * 分页查询
     */
    IPage<CmInventoryAgreementParam> getPage(Page<CmInventoryAgreement> page, CmInventoryAgreementParam cmInventoryAgreement);
}
