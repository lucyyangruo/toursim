package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.demand.params.CmDemandDemandParam;

import java.util.List;

/**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface ICmDemandDemandService extends IService<CmDemandDemand> {

    /**
     * 审批
     */
    Result<String> approval(CmDemandDemand cmDemandDemand);

    /**
     * 需求列表
     */
    Result<IPage<CmDemandDemandParam>> selectList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize);

    /**
     * 活动列表
     */
    Result<List<CmDemandActivity>> getActivityList();

    /**
     * app获取需求列表
     */
    IPage<CmDemandDemand> appGetDemandList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize);
}
