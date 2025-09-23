package org.jeecg.demand.service;

import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
public interface ICmDemandDemandMarketService extends IService<CmDemandDemandMarket> {

    Result<String> approval(CmDemandDemandMarket cmDemandDemandMarket);

    Result<String> appSaveSupply(CmDemandDemandMarket cmDemandDemandMarket);
}
