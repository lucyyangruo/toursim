package org.jeecg.demand.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.mqtoken.UserTokenContext;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.TokenUtils;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.mapper.CmDemandDemandMarketMapper;
import org.jeecg.demand.service.ICmDemandDemandMarketService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Description: cm_demand_demand_market
 * @Author: jeecg-boot
 * @Date:   2025-09-18
 * @Version: V1.0
 */
@Service
public class CmDemandDemandMarketServiceImpl extends ServiceImpl<CmDemandDemandMarketMapper, CmDemandDemandMarket> implements ICmDemandDemandMarketService {

    @Resource
    private ISysBaseAPI sysBaseAPI;

    @Override
    public Result<String> approval(CmDemandDemandMarket cmDemandDemandMarket) {
        String id = cmDemandDemandMarket.getId();
        CmDemandDemandMarket demandMarket = getById(id);
        if(!demandMarket.getDemandState().equals("1")){
            throw new RuntimeException("已经审批完成");
        }
        updateById(cmDemandDemandMarket);
        return Result.ok("审批成功");
    }

    @Override
    public Result<String> appSaveSupply(CmDemandDemandMarket cmDemandDemandMarket) {
        cmDemandDemandMarket.setDemandState("1");
        cmDemandDemandMarket.setDelFlag(CommonConstant.DEL_FLAG_0);
        save(cmDemandDemandMarket);
        return Result.ok("新增成功！");
    }

    @Override
    public IPage<CmDemandDemandMarket> getPage(Page<CmDemandDemandMarket> page, CmDemandDemandMarket cmDemandDemandMarket) {
        return baseMapper.getPage(page, cmDemandDemandMarket);
    }

    /**
     * app供应市场列表
     */
    @Override
    public Result<IPage<CmDemandDemandMarket>> getAppDemandList(CmDemandDemandMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize, String supplyType) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandDemandMarket> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandDemandMarket> pageList = this.baseMapper.getSupplyList(page, cmDemandSupplyMarket, supplyType);
        return Result.ok(pageList);
    }

    /**
     * 详情
     */
    @Override
    public CmDemandDemandMarket getDemandDetail(String id) {
        CmDemandDemandMarket market = getById(id);
        /*List<DictModel> models = sysBaseAPI.queryDictItemsByCode("industry_type");
        String category = "";
        for (DictModel model : models) {
            if (model.getValue().equals(market.getCategory())) {
                category = model.getText();
            }
        }*/
        market.setCategory(sysBaseAPI.translateDict("industry_type", market.getCategory()));
        market.setReleaseType(sysBaseAPI.translateDict("release_type", market.getReleaseType()));
        market.setServiceType(sysBaseAPI.translateDict("service_type", market.getServiceType()));
        return market;
    }

    @Override
    public IPage<CmDemandDemandMarket> getMineDemandMarket(CmDemandDemandMarket cmDemandDemandMarket, Integer pageNo, Integer pageSize) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandDemandMarket> page = new Page<>(pageNo, pageSize);
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        page = this.baseMapper.getMineDemandMarket(page, cmDemandDemandMarket,user.getUsername());
        return page;
    }


}
