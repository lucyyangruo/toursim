package org.jeecg.demand.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.demand.entity.CmDemandDemand;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.params.CmDemandDemandParam;

/**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface CmDemandDemandMapper extends BaseMapper<CmDemandDemand> {

    /**
     * app获取需求列表
     */
    IPage<CmDemandDemand> appGetDemandList(
            @Param("page") Page<CmDemandSupplyMarket> page,
            @Param("demand") CmDemandDemand cmDemandDemand
    );

    /**
     * 获取需求列表
     */
    IPage<CmDemandDemandParam> getList(@Param("page") Page<CmDemandDemand> page, @Param("demand") CmDemandDemand cmDemandDemand);

    /**
     * 定时更新需求状态
     */
    void updateDemandStatus();

    /**
     * 需求候选确认
     */
    void updateConfirm(@Param("demandId") String demandId);

    /**
     * 超过10天自动完成需求
     */
    void updateDemandByTime(@Param("demandIds") List<String> demandIds);

    /**
     * 获取待更新列表
     */
    List<CmDemandDemand> ListgetBeUpdateList();

    /**
     * 小程序待推送需求列表
     */
    List<CmDemandDemand> getDemandListTobeConfirmed(@Param("userId") String userId);

    /**
     * 后台消息推送
     */
    List<CmDemandDemand> getUnfinishedDemandList();

    IPage<CmDemandDemand> getMineDemand(@Param("page")Page<CmDemandSupplyMarket> page,
                                        @Param("demand") CmDemandDemand cmDemandDemand,
                                        @Param("userId") String userId);
}
