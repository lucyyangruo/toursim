package org.jeecg.b2b.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.store.entity.CmB2bStoreOrderItem;

import java.util.List;

public interface CmB2bStoreOrderItemMapper extends BaseMapper<CmB2bStoreOrderItem> {

    List<CmB2bStoreOrderItem> selectByOrderId(@Param("orderId") String orderId);

    List<CmB2bStoreOrderItem> selectByCollectiveItemIdAndStoreId(@Param("collectiveItemId") String collectiveItemId,
                                                                  @Param("storeId") String storeId);
}
