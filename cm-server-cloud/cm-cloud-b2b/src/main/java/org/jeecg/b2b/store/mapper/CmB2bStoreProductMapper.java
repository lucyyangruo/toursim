package org.jeecg.b2b.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.store.entity.CmB2bStoreProduct;

public interface CmB2bStoreProductMapper extends BaseMapper<CmB2bStoreProduct> {

    CmB2bStoreProduct selectByStoreIdAndCatalogId(@Param("storeId") String storeId,
                                                   @Param("catalogId") String catalogId);
}
