package org.jeecg.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.inventory.params.CmInventoryProductArchiveParam;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
public interface ICmInventoryProductArchiveService extends IService<CmInventoryProductArchive> {

    /**
     * 获取列表
     */
    IPage<CmInventoryProductArchiveParam> getPage(Page<CmInventoryProductArchive> page, CmInventoryProductArchive cmInventoryProductArchive);

    Result<String> add(CmInventoryProductArchive cmInventoryProductArchive);

    Result<String> update(CmInventoryProductArchive cmInventoryProductArchive);
}
