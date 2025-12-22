package org.jeecg.supply.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.supply.entity.CmSupplyProductArchive;
import org.jeecg.supply.params.CmSupplyProductArchiveParam;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
public interface ICmSupplyProductArchiveService extends IService<CmSupplyProductArchive> {

    /**
     * 获取列表
     */
    IPage<CmSupplyProductArchiveParam> getPage(Page<CmSupplyProductArchive> page, CmSupplyProductArchive cmSupplyProductArchive);
}
