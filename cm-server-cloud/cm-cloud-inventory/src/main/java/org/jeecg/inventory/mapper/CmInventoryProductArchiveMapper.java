package org.jeecg.inventory.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.inventory.params.CmInventoryProductArchiveParam;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
public interface CmInventoryProductArchiveMapper extends BaseMapper<CmInventoryProductArchive> {

    /**
     * 获取列表
     */
    IPage<CmInventoryProductArchiveParam> getPage(@Param("page") Page<CmInventoryProductArchive> page, @Param("archive") CmInventoryProductArchive cmInventoryProductArchive);

}
