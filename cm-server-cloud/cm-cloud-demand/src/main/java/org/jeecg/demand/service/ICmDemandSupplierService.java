package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplier;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.params.CmDemandDemandParam;

import java.util.Map;

/**
 * @Description: 供应
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface ICmDemandSupplierService extends IService<CmDemandSupplier> {

    /**
     * 供应列表
     */
    Result<IPage<CmDemandSupplier>> selectList(CmDemandSupplier cmDemandSupplier, Integer pageNo, Integer pageSize);

    /**
     * 意向申请
     */
    Result<String> appApply(CmDemandSupplier cmDemandSupplier);

    /**
     * 判断用户是否申请
     */
    Map<String, Object> isApply(String id);

    /**
     * 确认中选列表
     */
    Result<IPage<CmDemandSupplier>> selectedList(CmDemandSupplier cmDemandSupplier, Integer pageNo, Integer pageSize);
    /**
     *  个人中心-我的意向申报
     */
    IPage<CmDemandDemandParam> getMineDeclare(CmDemandDemand demand, Integer pageNo, Integer pageSize);

    /**
     * 更新意向
     */
    Result<String> updateSupplier(CmDemandSupplier cmDemandSupplier);

    /**
     * 合同-供应列表
     */
    // Result<CmDemandSupplier> querySupplierList(String demandId);
}
