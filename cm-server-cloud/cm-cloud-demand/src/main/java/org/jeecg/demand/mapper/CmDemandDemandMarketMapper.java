package org.jeecg.demand.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
public interface CmDemandDemandMarketMapper extends BaseMapper<CmDemandDemandMarket> {
    IPage<CmDemandDemandMarket> getPage(@Param("page") Page<CmDemandDemandMarket> page, @Param("demandMarket") CmDemandDemandMarket cmDemandDemandMarket);

    /**
     * app供应市场列表
     */
    IPage<CmDemandDemandMarket> getSupplyList(@Param("page") Page<CmDemandDemandMarket> page, @Param("market") CmDemandDemandMarket cmDemandSupplyMarket, @Param("supplyType") String supplyType);

    Page<CmDemandDemandMarket> getMineDemandMarket(@Param("page") Page<CmDemandDemandMarket> page, @Param("demandMarket") CmDemandDemandMarket cmDemandSupplyMarket, @Param("username")  String username);
}
