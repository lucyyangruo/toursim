package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandActivity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 活动
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface ICmDemandActivityService extends IService<CmDemandActivity> {

    /**
     * 活动列表
     */
    Result<IPage<CmDemandActivity>> selectList(CmDemandActivity cmDemandActivity, Integer pageNo, Integer pageSize);

    /**
     * app活动列表
     */
    List<CmDemandActivity> appActivityList();

    /**
     * 活动更新
     */
    Result<String> update(CmDemandActivity cmDemandActivity);

    /**
     * 删除活动
     */
    Result<String> remove(String id);

    /**
     * 批量删除
     */
    Result<String> removeBatch(List<String> list);
}
