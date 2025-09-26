package org.jeecg.demand.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandActivity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.demand.entity.CmDemandDemand;

/**
 * @Description: 活动
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface CmDemandActivityMapper extends BaseMapper<CmDemandActivity> {

    /**
     * app活动列表
     */
    List<CmDemandActivity> appActivityList();

    /**
     * 活动列表
     */
    IPage<CmDemandActivity> getPage(
            @Param("page") Page<CmDemandActivity> page,
            @Param("activity") CmDemandActivity cmDemandActivity
    );
}
