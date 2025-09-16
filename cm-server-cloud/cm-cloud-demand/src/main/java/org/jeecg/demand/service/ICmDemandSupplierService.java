package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandSupplier;
import com.baomidou.mybatisplus.extension.service.IService;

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
}
