package org.jeecg.demand.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplier;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.demand.params.CmDemandDemandParam;

/**
 * @Description: 供应
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
public interface CmDemandSupplierMapper extends BaseMapper<CmDemandSupplier> {

    /**
     * 供应列表
     */
    IPage<CmDemandSupplier> page(@Param("page") Page<CmDemandSupplier> page, @Param("supplier")CmDemandSupplier cmDemandSupplier);

    /**
     * 非候选更新
     */
    void candidateNonUpdate(@Param("list") List<String> supplierIdList, @Param("demandId") String demandId);
    /**
     * 候选更新
     */
    void candidateUpdate(@Param("list") List<String> supplierIdList, @Param("demandId") String demandId);
    /**
     * 候选确认
     */
    void updateConfirm(String demandId);
    /**
     * 非候选确认
     */
    void updateNonConfirm(String demandId);
    /**
     * 所有非候选
     */
    void candidateAllNonUpdate(String demandId);

    /**
     * 确认中选列表
     */
    IPage<CmDemandSupplier> selectedList(@Param("supplier") CmDemandSupplier cmDemandSupplier, @Param("page") Page<CmDemandSupplier> page);

    /**
     * 入选未中选
     */
    void submitCandidates(@Param("list") List<String> supplierIds, @Param("demandId") String demandId);

    /**
     * 获取入选信息
      */
    List<CmDemandSupplier> selectcandidateListByDemandId(@Param("demandId") String id);

    /**
     *  个人中心-我的意向申报
     */
    IPage<CmDemandDemandParam> getMineDeclare(@Param("page") Page<CmDemandDemand> page, @Param("demand")CmDemandDemand demand, @Param("id")String id);

}
