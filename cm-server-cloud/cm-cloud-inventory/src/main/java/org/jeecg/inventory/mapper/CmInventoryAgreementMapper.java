package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryAgreement;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.inventory.params.CmInventoryAgreementParam;

/**
 * @Description: cm_inventory_agreement
 * @Author: jeecg-boot
 * @Date:   2025-10-29
 * @Version: V1.0
 */
public interface CmInventoryAgreementMapper extends BaseMapper<CmInventoryAgreement> {

    /**
     * 分页查询
     */
    IPage<CmInventoryAgreementParam> getPage(@Param("page") Page<CmInventoryAgreement> page, @Param("agreement") CmInventoryAgreementParam cmInventoryAgreement);
}
