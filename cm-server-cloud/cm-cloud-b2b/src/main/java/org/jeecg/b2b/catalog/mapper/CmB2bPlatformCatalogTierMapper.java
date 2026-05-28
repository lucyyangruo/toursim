package org.jeecg.b2b.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalogTier;

import java.util.List;

@Mapper
public interface CmB2bPlatformCatalogTierMapper extends BaseMapper<CmB2bPlatformCatalogTier> {

    List<CmB2bPlatformCatalogTier> selectByCatalogIds(@Param("catalogIds") List<String> catalogIds);
}
