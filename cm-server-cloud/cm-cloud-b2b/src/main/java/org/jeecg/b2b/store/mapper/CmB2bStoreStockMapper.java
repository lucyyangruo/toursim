package org.jeecg.b2b.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.store.entity.CmB2bStoreStock;

public interface CmB2bStoreStockMapper extends BaseMapper<CmB2bStoreStock> {

    CmB2bStoreStock selectByStoreProduct(@Param("storeId") String storeId,
                                         @Param("productId") String productId);
}
