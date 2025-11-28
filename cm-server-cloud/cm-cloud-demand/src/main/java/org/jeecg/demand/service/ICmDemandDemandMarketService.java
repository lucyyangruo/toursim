package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.demand.entity.CmDemandSupplyMarket;

/**
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
public interface ICmDemandDemandMarketService extends IService<CmDemandDemandMarket> {

    Result<String> approval(CmDemandDemandMarket cmDemandDemandMarket);

    Result<String> appSaveSupply(CmDemandDemandMarket cmDemandDemandMarket);

    IPage<CmDemandDemandMarket> getPage(Page<CmDemandDemandMarket> page, CmDemandDemandMarket cmDemandDemandMarket);

    /**
     * app供应市场列表
     */
    Result<IPage<CmDemandDemandMarket>> getAppDemandList(CmDemandDemandMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize, String supplyType);

    /**
     * 详情
     */
    CmDemandDemandMarket getDemandDetail(String id);


    IPage<CmDemandDemandMarket> getMineDemandMarket(CmDemandDemandMarket cmDemandDemandMarket, Integer pageNo, Integer pageSize);
}
