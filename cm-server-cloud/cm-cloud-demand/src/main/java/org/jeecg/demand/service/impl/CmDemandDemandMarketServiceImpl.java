package org.jeecg.demand.service.impl;

import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import org.jeecg.demand.mapper.CmDemandDemandMarketMapper;
import org.jeecg.demand.service.ICmDemandDemandMarketService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
@Service
public class CmDemandDemandMarketServiceImpl extends ServiceImpl<CmDemandDemandMarketMapper, CmDemandDemandMarket> implements ICmDemandDemandMarketService {

    @Override
    public Result<String> approval(CmDemandDemandMarket cmDemandDemandMarket) {
        if(!cmDemandDemandMarket.getDemandState().equals("1")){
            throw new RuntimeException("已经审批完成");
        }
        updateById(cmDemandDemandMarket);
        return Result.ok("审批成功");
    }

    @Override
    public Result<String> appSaveSupply(CmDemandDemandMarket cmDemandDemandMarket) {
        cmDemandDemandMarket.setDemandState("1");
        save(cmDemandDemandMarket);
        return Result.ok("新增成功！");
    }
}
