package org.jeecg.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.demand.params.CandidatesSubmitParams;
import org.jeecg.demand.params.CmDemandDemandParam;
import org.jeecg.demand.params.candidateParam;

import java.util.List;
import java.util.Map;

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

    /**
     * app需求详情
     */
    Result<Map<String, Object>> getAppDemandDetail(String id, Boolean isPersonal);

    /**
     * 修改
     */
    Result<String> update(CmDemandDemand cmDemandDemand);

    /**
     *  删除
     */
    Result<String> remove(String id);

    /**
     * 批量删除
     */
    Result<String> removeBatch(List<String> list);

    /**
     * 定时更新需求状态
     */
    Result<String> updateDemandStatus();

    /**
     * 获取候选列表
     */
    Result<?> getCandidateList(String demandId);

    /**
     *  候选提交
     */
    Result<String> candidateSubmit(candidateParam param);

    /**
     * 候选确认
     */
    Result<String> confirmSupplier(String demandId);

    /**
     * 个人中心需求、供应数量
     */
    Map<String, Object> getDemandSupplyCount();

    /**
     * 需求下拉列表
     */
    Result<?> queryDemandList();

    /**
     * 提交候选
     */
    Result<?> submitCandidates(CandidatesSubmitParams candidatesSubmitParams);

    /**
     * 消息推送
     */
    Result<?> demandPushMsg();

    /**
     * 小程序消息推送
     */
    Result<?> miniDemandPushMsg();

    IPage<CmDemandDemand> getMineDemand(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize);
}
