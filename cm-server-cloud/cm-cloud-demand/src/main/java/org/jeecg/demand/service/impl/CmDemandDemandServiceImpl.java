package org.jeecg.demand.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import kotlin.jvm.internal.Lambda;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.config.mqtoken.UserTokenContext;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.TokenUtils;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.mapper.CmDemandActivityMapper;
import org.jeecg.demand.mapper.CmDemandDemandMapper;
import org.jeecg.demand.mapper.CmDemandSupplierMapper;
import org.jeecg.demand.mapper.CmDemandSupplyMarketMapper;
import org.jeecg.demand.params.CandidatesSubmitParams;
import org.jeecg.demand.params.CmDemandDemandParam;
import org.jeecg.demand.params.candidateParam;
import org.jeecg.demand.service.ICmDemandDemandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Service
public class CmDemandDemandServiceImpl extends ServiceImpl<CmDemandDemandMapper, CmDemandDemand> implements ICmDemandDemandService {

    @Resource
    private CmDemandActivityMapper activityMapper;
    @Resource
    private CmDemandSupplierMapper supplierMapper;
    @Resource
    private CmDemandSupplyMarketMapper supplyMarketMapper;
    @Resource
    private ISysBaseAPI sysBaseAPI;
    @Resource
    private CommonAPI commonAPI;

    /**
     * 审批
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> approval(CmDemandDemand cmDemandDemand) {
        String id = cmDemandDemand.getId();
        CmDemandDemand demand = getById(id);
        String demandState = demand.getDemandState();
        String approvalStatus = demand.getApprovalStatus();
        if ("1".equals(approvalStatus) && ObjectUtil.isEmpty(demandState)) {
            if ("2".equals(cmDemandDemand.getApprovalStatus())) {
                cmDemandDemand.setDemandState("1"); // 需求状态：招募中
            }
            this.updateById(cmDemandDemand);
            return Result.ok("审批成功");
        } else {
            return Result.error("审批失败，当前状态不可审批");
        }
    }

    /**
     * 需求列表
     */
    @Override
    public Result<IPage<CmDemandDemandParam>> selectList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize) {
        Page<CmDemandDemand> page = new Page<>(pageNo, pageSize);
        IPage<CmDemandDemandParam> pageList = this.baseMapper.getList(page, cmDemandDemand);
        return Result.OK(pageList);
    }

    /**
     * 活动列表
     */
    @Override
    public Result<List<CmDemandActivity>> getActivityList() {
        return Result.ok(activityMapper.appActivityList());
    }

    /**
     * app获取需求列表
     */
    @Override
    public IPage<CmDemandDemand> appGetDemandList(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        return this.baseMapper.appGetDemandList(page, cmDemandDemand);
    }

    /**
     * app需求详情
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> getAppDemandDetail(String id, Boolean isPersonal) {
        CmDemandDemand demand = getById(id);
        // 活动详情
        String activityId = demand.getActivityId();
        CmDemandActivity activity = activityMapper.selectById(activityId);
        Map<String, Object> activityMap = new HashMap<>();
        activityMap.put("title", activity.getActivityTitle());
        activityMap.put("cover", activity.getCover());
        // todo: 创建单位
        activityMap.put("unit", "创建单位");

        // 候选详情
        Map<String, Object> candidateInfo = new HashMap<>();
        Long total = supplierMapper.selectCount(new LambdaQueryWrapper<CmDemandSupplier>().eq(CmDemandSupplier::getDemandId, id));
        candidateInfo.put("total", total); //报名数量
        if (!("1".equals(demand.getDemandState()) || "5".equals(demand.getDemandState()))) {
            List<CmDemandSupplier> candidateList = supplierMapper.selectcandidateListByDemandId(id);
            List<String> titleList = candidateList.stream().map(CmDemandSupplier::getSupplierName).collect(Collectors.toList());
            candidateInfo.put("candidateNum", candidateList.size());   // 候选数量
            candidateInfo.put("suppliers", titleList);  // 候选列表
        }

        // 中标详情
        List<CmDemandSupplier> supplierNames = null;
        if ("4".equals(demand.getDemandState())) {
            supplierNames = supplierMapper.selectList(new LambdaQueryWrapper<CmDemandSupplier>().eq(CmDemandSupplier::getDemandId, id).eq(CmDemandSupplier::getListedFlag, "6"));
        }

        // 需求详情
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String startDate = DateUtils.date2Str(demand.getStartDate(), format);
        String endDate = DateUtils.date2Str(demand.getEndDate(), format);
        String contact = demand.getContact();
        String contactName = demand.getContactName();
        /*List<DictModel> models = sysBaseAPI.queryDictItemsByCode("industry_type");
        String demandType = "";
        for (DictModel model : models) {
            if (model.getValue().equals(demand.getDemandType())) {
                demandType = model.getText();
            }
        }
        List<DictModel> demandState = sysBaseAPI.queryDictItemsByCode("demandState");
        String demandStateText = "";
        for (DictModel model : demandState) {
            if (model.getValue().equals(demand.getDemandState())) {
                demandStateText = model.getText();
            }
        }*/
        Map<String, Object> demandMap = new HashMap<>();
        demandMap.put("demandType", sysBaseAPI.translateDict("industry_type", demand.getDemandType()));
        demandMap.put("demandBudget", demand.getDemandBudget());
        demandMap.put("deadline", startDate + "-" + endDate);
        demandMap.put("contact", contactName + "-" + contact);
        demandMap.put("demandContent", demand.getDemandContent());
        demandMap.put("demandTitle", demand.getDemandTitle());
        demandMap.put("attachment", demand.getAttachment());
        demandMap.put("demandState", demand.getDemandState());
        demandMap.put("demandStateText", sysBaseAPI.translateDict("demandState", demand.getDemandState()));
        demandMap.put("serviceType", sysBaseAPI.translateDict("service_type", demand.getServiceType()));
        if (isPersonal) {
            // 个人中心展示审批结果
            demandMap.put("approvalStatus", sysBaseAPI.translateDict("demand_state", demand.getApprovalStatus()));
            demandMap.put("remark", demand.getRemark());
        }

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = sysUser.getId();

        Map<String, Object> result = new HashMap<>();
        result.put("activity", activityMap);        // 活动信息
        result.put("candidate", candidateInfo);     // 候选信息
        result.put("supply", supplierNames);         // 中标信息
        result.put("demand", demandMap);            // 需求信息
        result.put("isSelf", userId.equals(demand.getPublisher())); // 是否当前用户发布
        return Result.ok(result);
    }

    /**
     * 修改
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(CmDemandDemand cmDemandDemand) {
        String demandId = cmDemandDemand.getId();
        CmDemandDemand demand = getById(demandId);
        String demandState = demand.getDemandState();
        String approvalStatus = demand.getApprovalStatus();
        // 审批未通过
        if (!approvalStatus.equals("1")) {
            return Result.error("当前无法修改");
        }
        // 需求已失效
        if ("5".equals(demandState)) {
            return Result.error("需求已失效，无法修改");
        }
        // 需求已有人报名申请
        Long l = supplierMapper.selectCount(new LambdaQueryWrapper<CmDemandSupplier>().eq(CmDemandSupplier::getDemandId, demandId));
        if (l > 0) {
            return Result.error("需求已有人报名申请，无法修改");
        }
        updateById(cmDemandDemand);
        return Result.ok("修改成功");
    }

    /**
     *  删除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> remove(String id) {
        Long l = supplierMapper.selectCount(new LambdaQueryWrapper<CmDemandSupplier>().eq(CmDemandSupplier::getDemandId, id));
        if (l > 0) {
            return Result.error("需求已有人报名申请，无法删除");
        }
        removeById(id);
        return Result.ok("删除成功");
    }

    /**
     * 批量删除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> removeBatch(List<String> list) {
        Long l = supplierMapper.selectCount(new LambdaQueryWrapper<CmDemandSupplier>().in(CmDemandSupplier::getDemandId, list));
        if (l > 0) {
            return Result.error("需求已有人报名申请，无法删除");
        }
        removeByIds(list);
        return Result.OK("批量删除成功!");
    }

    /**
     * 定时更新需求状态
     */
    @Override
    public Result<String> updateDemandStatus() {
        // 更新需求状态
        baseMapper.updateDemandStatus();
        // todo 需求超过10天，自动完成需求
        /*LocalDateTime currentDateTime = LocalDateTime.now();
        List<String> demandIds = new ArrayList<>();
        List<CmDemandDemand> list = baseMapper.ListgetBeUpdateList();
        for (CmDemandDemand demandDemand : list) {
            Date createTime = demandDemand.getCreateTime();
            LocalDateTime inputDateTime = createTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            // 判断距今是否超过10天
            if (Duration.between(inputDateTime, currentDateTime).toDays() > 10) {
                demandIds.add(demandDemand.getId());
            }
        }
        // 更新需求状态
        baseMapper.updateDemandByTime(demandIds);*/
        return Result.ok("更新完成");
    }

    /**
     * 获取候选列表
     */
    @Override
    public Result<?> getCandidateList(String demandId) {
        // 校验需求状态（招募中）
        CmDemandDemand demand = getById(demandId);
        String demandState = demand.getDemandState();
        if (!"1".equals(demandState)) {
            return Result.error("当前不可选择");
        }
        LambdaQueryWrapper<CmDemandSupplier> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmDemandSupplier::getDemandId, demandId);
        List<CmDemandSupplier> list = supplierMapper.selectList(wrapper);
        // 未确认
        List<CmDemandSupplier> unconfirmedList = list.stream().filter(item -> "1".equals(item.getListedFlag())).collect(Collectors.toList());
        // 候选确认
        List<CmDemandSupplier> confirmedList = list.stream().filter(item -> "2".equals(item.getListedFlag())).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();
        result.put("unconfirmedList", unconfirmedList);
        result.put("confirmedList", confirmedList);
        return Result.ok(result);
    }

    /**
     *  候选提交
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> candidateSubmit(candidateParam param) {
        String demandId = param.getDemandId();
        List<String> supplierIdList = param.getSupplierIdList();
        CmDemandDemand demand = getById(demandId);
        if (!(demand.getDemandState().equals("1") && "2".equals(demand.getApprovalStatus()))) {
            return Result.error("当前不可选择");
        }
        if (supplierIdList.isEmpty()) {
            // 所有非候选
            supplierMapper.candidateAllNonUpdate(demandId);
        } else {
            // 非候选更新
            supplierMapper.candidateNonUpdate(supplierIdList, demandId);
            // 候选更新
            supplierMapper.candidateUpdate(supplierIdList, demandId);
        }

        return Result.ok("提交成功");
    }

    /**
     * 候选确认
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> confirmSupplier(String demandId) {
        CmDemandDemand demand = getById(demandId);
        if (!(demand.getDemandState().equals("1") && "2".equals(demand.getApprovalStatus()))) {
            return Result.error("当前不可确认");
        }
        // 判断是否有供应
        Long supplierCount = supplierMapper.selectCount(new LambdaQueryWrapper<CmDemandSupplier>()
                .eq(CmDemandSupplier::getDemandId, demandId)
                .eq(CmDemandSupplier::getListedFlag, "2"));
        if (supplierCount == 0) {
            return Result.error("当前无候选供应，无法确认");
        }
        // 供应候选确认
        supplierMapper.updateConfirm(demandId);
        supplierMapper.updateNonConfirm(demandId);
        // 需求候选确认
        baseMapper.updateConfirm(demandId);
        return Result.ok("确认成功");
    }

    /**
     * 个人中心需求、供应数量
     */
    @Override
    public Map<String, Object> getDemandSupplyCount() {
        String userId = ((LoginUser) SecurityUtils.getSubject().getPrincipal()).getId();
        Long demandNumber = baseMapper.selectCount(
                new LambdaQueryWrapper<CmDemandDemand>()
                        .eq(CmDemandDemand::getPublisher, userId)
        );
        Long supplierNumber = supplyMarketMapper.selectCount(
                new LambdaQueryWrapper<CmDemandSupplyMarket>()
                        .eq(CmDemandSupplyMarket::getCreateBy, userId)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("demandNumber", demandNumber);
        result.put("supplierNumber", supplierNumber);
        return result;
    }

    /**
     * 合同需求下拉列表
     */
    @Override
    public Result<?> queryDemandList() {
        LambdaQueryWrapper<CmDemandDemand> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmDemandDemand::getDemandState, "3");
        List<CmDemandDemand> list = list(wrapper);
        return Result.ok(list);
    }

    /**
     * 提交中选
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> submitCandidates(CandidatesSubmitParams candidatesSubmitParams) {
        // 更新需求信息
        String demandId = candidatesSubmitParams.getDemandId();
        CmDemandDemand demand = getById(demandId);
        if (!"3".equals(demand.getDemandState())) {
            return Result.error("当前不可选择");
        }
        CmDemandDemand demandDemand = new CmDemandDemand();
        demandDemand.setDemandState("4").setId(demandId);
        updateById(demandDemand);
        // 更新供应信息
        List<String> supplierIds = candidatesSubmitParams.getSupplierIds();
        for (String supplierId : supplierIds) {
            CmDemandSupplier supplier = new CmDemandSupplier();
            supplier.setId(supplierId).setListedFlag("6");  // 中选
            supplierMapper.updateById(supplier);
        }
        supplierMapper.submitCandidates(supplierIds, demandId);  // 入选未中选
        return Result.ok("提交成功");
    }

    /**
     * 消息推送
     */
    @Override
    public Result<?> demandPushMsg() {
        String userId = ((LoginUser) SecurityUtils.getSubject().getPrincipal()).getId();
        Set<String> userAuths = commonAPI.queryUserAuths(userId);
        if (userAuths.contains("demand:cm_demand_demand:add")) { // 权限判断
            // 未完成的需求列表
            List<CmDemandDemand> list = baseMapper.getUnfinishedDemandList();
            return Result.ok(list);
        } else {
            return Result.error("无权限，无需推送");
        }
    }

    /**
     * 小程序消息推送
     */
    @Override
    public Result<?> miniDemandPushMsg() {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (ObjectUtil.isEmpty(user)) {
            return Result.error("用户未登录");
        }
        String userId = user.getId();
        List<CmDemandDemand> demandList = baseMapper.getDemandListTobeConfirmed(userId);
        return Result.ok(demandList);
    }

    @Override
    public IPage<CmDemandDemand> getMineDemand(CmDemandDemand cmDemandDemand, Integer pageNo, Integer pageSize) {
        UserTokenContext.setToken(TokenUtils.getTemporaryToken());
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<CmDemandSupplyMarket> page = new Page<>(pageNo, pageSize);
        return this.baseMapper.getMineDemand(page, cmDemandDemand,user.getId());
    }

}
