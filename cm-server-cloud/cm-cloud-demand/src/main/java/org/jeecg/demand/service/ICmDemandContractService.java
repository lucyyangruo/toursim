package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandContract;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 合同
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface ICmDemandContractService extends IService<CmDemandContract> {

    /**
     * 合同列表
     */
    Result<IPage<CmDemandContract>> selectList(CmDemandContract cmDemandContract, Integer pageNo, Integer pageSize);
}
