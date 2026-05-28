package org.jeecg.b2b.collective.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrder;
import org.jeecg.b2b.collective.vo.PendingOrderGroupVO;

import java.util.List;

public interface CmB2bCollectiveOrderMapper extends BaseMapper<CmB2bCollectiveOrder> {

    /**
     * Query pending store_order_items grouped by catalog (for admin).
     * catalogId and supplierId are both optional filters.
     */
    List<PendingOrderGroupVO> getPendingOrders(@Param("catalogId") String catalogId,
                                               @Param("supplierId") String supplierId);

    /**
     * Check if there's any collective order with orderStatus in (0,1,2) for this catalog/supplier.
     * Used for idempotent check: hasActiveCollective.
     */
    List<CmB2bCollectiveOrder> selectActiveBySupplierAndCatalog(@Param("supplierId") String supplierId,
                                                                 @Param("catalogId") String catalogId);
}
