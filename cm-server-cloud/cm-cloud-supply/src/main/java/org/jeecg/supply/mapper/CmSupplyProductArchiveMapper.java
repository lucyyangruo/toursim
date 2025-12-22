package org.jeecg.supply.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.supply.entity.CmSupplyProductArchive;
import org.jeecg.supply.params.CmSupplyProductArchiveParam;

/**
 * @Description: 商品档案
 * @Author: jeecg-boot
 * @Date:   2025-11-10
 * @Version: V1.0
 */
public interface CmSupplyProductArchiveMapper extends BaseMapper<CmSupplyProductArchive> {

    /**
     * 获取列表
     */
    IPage<CmSupplyProductArchiveParam> getPage(@Param("page") Page<CmSupplyProductArchive> page, @Param("archive") CmSupplyProductArchive cmSupplyProductArchive);

}
