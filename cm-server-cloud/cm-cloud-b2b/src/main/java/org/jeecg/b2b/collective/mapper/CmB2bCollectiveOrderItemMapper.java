package org.jeecg.b2b.collective.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrderItem;

import java.util.List;

public interface CmB2bCollectiveOrderItemMapper extends BaseMapper<CmB2bCollectiveOrderItem> {

    List<CmB2bCollectiveOrderItem> selectByCollectiveOrderId(@Param("collectiveOrderId") String collectiveOrderId);

    List<CmB2bCollectiveOrderItem> selectByCollectiveOrderIds(@Param("ids") List<String> ids);
}
