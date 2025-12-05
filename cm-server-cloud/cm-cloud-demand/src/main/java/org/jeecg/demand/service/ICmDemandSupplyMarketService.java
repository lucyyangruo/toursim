package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.demand.params.CmDemandSupplyMaketParam;

import java.util.List;

/**
 * @Description: 供应市场
 * @Author: jeecg-boot
 * @Date:   2025-09-10
 * @Version: V1.0
 */
public interface ICmDemandSupplyMarketService extends IService<CmDemandSupplyMarket> {

    /**
     * 新增供应
     */
    Result<String> saveSupply(CmDemandSupplyMarket cmDemandSupplyMarket);

    /**
     * 列表查询
     */
    Result<IPage<CmDemandSupplyMarket>> selectList(CmDemandSupplyMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize);

    /**
     * 新增供应（app）
     */
    Result<String> appSaveSupply(CmDemandSupplyMarket cmDemandSupplyMarket);

    /**
     * app供应列表
     */
    Result<IPage<CmDemandSupplyMarket>> getSupplyList(CmDemandSupplyMarket cmDemandSupplyMarket, Integer pageNo, Integer pageSize, String supplyType);

    /**
     * 供应审批
     */
    Result<String> approval(CmDemandSupplyMarket cmDemandSupplyMarket);

    /**
     * 详情
     */
    CmDemandSupplyMarket getSupplyDetail(String id);

    /**
     * 个人中心-供应市场
     */
    IPage<CmDemandSupplyMarket> getMineSupplyMarket(CmDemandSupplyMarket supplyMarket, Integer pageNo, Integer pageSize);
}
