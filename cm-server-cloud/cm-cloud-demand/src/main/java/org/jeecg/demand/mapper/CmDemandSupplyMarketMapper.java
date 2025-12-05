package org.jeecg.demand.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 供应市场
 * @Author: jeecg-boot
 * @Date:   2025-09-10
 * @Version: V1.0
 */
public interface CmDemandSupplyMarketMapper extends BaseMapper<CmDemandSupplyMarket> {
    IPage<CmDemandSupplyMarket> getSupplyList(
            @Param("page") Page<CmDemandSupplyMarket> page,
            @Param("market") CmDemandSupplyMarket cmDemandSupplyMarket,
            @Param("supplyType") String supplyType
    );

    IPage<CmDemandSupplyMarket> getPage(@Param("page") Page<CmDemandSupplyMarket> page, @Param("market")CmDemandSupplyMarket cmDemandSupplyMarket);

    Page<CmDemandSupplyMarket> getMineSupplyMarket(
            @Param("page") Page<CmDemandSupplyMarket> page,
            @Param("market") CmDemandSupplyMarket supplyMarket,
            @Param("username") String username
    );
}
