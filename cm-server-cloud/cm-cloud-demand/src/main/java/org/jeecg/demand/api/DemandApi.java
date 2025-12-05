package org.jeecg.demand.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.demand.entity.*;
import org.jeecg.demand.params.CandidatesSubmitParams;
import org.jeecg.demand.params.CmDemandDemandParam;
import org.jeecg.demand.service.*;
import org.jeecg.demand.service.impl.CmDemandDemandServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/09/11/15:25
 * @Description:
 */
@RestController
@Api(tags="供应市场API")
@RequestMapping("/demand/demandApi")
public class DemandApi {
    @Value(value="${jeecg.uploadType}")
    private String uploadType;
    @Resource
    private ICmDemandDemandService demandService;
    @Resource
    private ICmDemandActivityService activityService;
    @Resource
    private ICmDemandSupplierService supplierService;
    @Resource
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmDemandDemandMarketService demandMarketService;
    @Autowired
    private ICmDemandSupplyMarketService supplyMarketService;

    /**
     * 新增需求
     */
    @ApiOperation(value="app需求添加", notes="app需求添加")
    @PostMapping(value = "/appAdd")
    public Result<String> add(@RequestBody CmDemandDemand cmDemandDemand) {
        String activityId = cmDemandDemand.getActivityId();
        CmDemandActivity activity = activityService.getById(activityId);
        Date startDate = activity.getStartDate();
        Date endDate = activity.getEndDate();
        Date demandStartDate = cmDemandDemand.getStartDate();
        Date demandEndDate = cmDemandDemand.getEndDate();
        // 判断需求时间是否在活动时间范围内
        if (!DateUtils.isDemandWithinActivity(startDate, endDate, demandStartDate, demandEndDate)) {
            return Result.error("所选时间不在活动时间范围内！");
        }
        // 判断当前时间是否在需求开始结束时间之内
        /*if (!DateUtils.isCurrentTimeInRange(demandStartDate, demandEndDate)) {
            return Result.error("当前时间不在需求时间范围内！");
        }*/
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        cmDemandDemand.setPublisher(sysUser.getId());
        cmDemandDemand.setApprovalStatus("1");  // 待审核
        cmDemandDemand.setDelFlag(CommonConstant.DEL_FLAG_0);
//         cmDemandDemand.setDemandState("1");
        demandService.save(cmDemandDemand);
        return Result.OK("添加成功！");
    }

    /**
     * 需求列表
     */
    @IgnoreAuth
    @ApiOperation(value="app需求列表", notes="app需求列表")
    @GetMapping(value = "/appGetDemandList")
    public Result<IPage<CmDemandDemand>> appGetDemandList(
            CmDemandDemand cmDemandDemand,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize
    ) {
        return Result.OK(demandService.appGetDemandList(cmDemandDemand,pageNo, pageSize));
    }

    /**
     * 活动列表
     */
    @IgnoreAuth
    @ApiOperation(value="app活动列表", notes="app活动列表")
    @GetMapping(value = "/appActivityList")
    public Result<List<CmDemandActivity>> appActivityList() {
        return Result.OK(activityService.appActivityList());
    }

    /**
     * 意向申请
     */
    @ApiOperation(value="app意向申请", notes="app意向申请")
    @PostMapping(value = "/appApply")
    public Result<String> appApply(@RequestBody CmDemandSupplier cmDemandSupplier) {
        return supplierService.appApply(cmDemandSupplier);
    }

    /**
     * app需求详情
     */
    @ApiOperation(value="app需求详情", notes="app需求详情")
    @PostMapping(value = "/getAppDemandDetail")
    public Result<Map<String, Object>> getAppDemandDetail(@RequestParam("id") String id) {
        return demandService.getAppDemandDetail(id, false);
    }

    /**
     * 判断用户是否申请
     */
    @ApiOperation(value="app判断用户是否申请", notes="app判断用户是否申请")
    @GetMapping(value = "/isApply")
    public Result<Map<String, Object>> isApply(@RequestParam("id") String id) {
        return Result.OK(supplierService.isApply(id));
    }

    /**
     * 个人中心需求、供应数量
     */
    @ApiOperation(value="app获取需求供应数量", notes="app获取需求供应数量")
    @GetMapping(value = "/getDemandSupplyCount")
    public Result<Map<String, Object>> getDemandSupplyCount() {
        return Result.OK(demandService.getDemandSupplyCount());
    }
    /**
     * 个人中心我的需求
     */
    @ApiOperation(value="个人中心我的活动需求", notes="个人中心我的活动需求")
    @GetMapping(value = "/getMineDemand")
    public Result<IPage<CmDemandDemand>> getMineDemand(  CmDemandDemand cmDemandDemand,
                                                       @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(demandService.getMineDemand(cmDemandDemand,pageNo,pageSize));
    }
    /**
     * 个人中心我的需求
     */
    @ApiOperation(value="个人中心我的需求", notes="个人中心我发布的需求")
    @GetMapping(value = "/getMineDemandMarket")
    public Result<IPage<CmDemandDemandMarket>> getMineDemandMarket(CmDemandDemandMarket cmDemandDemandMarket,
                                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(demandMarketService.getMineDemandMarket(cmDemandDemandMarket,pageNo,pageSize));
    }
    /**
     * 个人中心-供应市场
     */
    @ApiOperation(value="个人中心-供应市场", notes="个人中心-供应市场")
    @GetMapping(value = "/getMineSupplierMarket")
    public Result<IPage<CmDemandSupplyMarket>> getMineSupplierMarket(CmDemandSupplyMarket supplyMarket,
                                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(supplyMarketService.getMineSupplyMarket(supplyMarket,pageNo,pageSize));
    }
    /**
     * 个人中心-我的意向申报
     */
    @ApiOperation(value="个人中心-我的意向申报", notes="个人中心-我的意向申报")
    @GetMapping(value = "/getMineDeclare")
    public Result<IPage<CmDemandDemandParam>> getMineDeclare(CmDemandDemand demand,
                                                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(supplierService.getMineDeclare(demand,pageNo,pageSize));
    }
    /**
     * 添加候选人
     */
    @ApiOperation(value="添加候选人", notes="添加候选人")
    @PostMapping(value = "/addCandidate")
    public Result<?> addCandidate(@RequestBody CandidatesSubmitParams candidatesSubmitParams) {
        return demandService.submitCandidates(candidatesSubmitParams);
    }
    /**
     * 添加中选
     */
    @ApiOperation(value="添加中选", notes="添加中选")
    @PostMapping(value = "/addSelected")
    public Result<?> addSelected(@RequestBody CandidatesSubmitParams candidatesSubmitParams) {
        return demandService.submitCandidates(candidatesSubmitParams);
    }

    /**
     * 个人中心-需求详情接口
     */
    @ApiOperation(value="个人中心-需求详情", notes="个人中心-需求详情")
    @GetMapping(value = "/getDemandDetail")
    public Result<Map<String, Object>> getDemandDetail(@RequestParam("id") String id) {
        return demandService.getAppDemandDetail(id, true);
    }
}
