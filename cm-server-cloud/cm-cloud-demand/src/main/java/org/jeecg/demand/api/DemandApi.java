package org.jeecg.demand.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.service.ICmDemandActivityService;
import org.jeecg.demand.service.ICmDemandDemandService;
import org.jeecg.demand.service.ICmDemandSupplierService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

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

    /**
     * 新增需求
     */
    @IgnoreAuth
    @ApiOperation(value="app需求添加", notes="app需求添加")
    @PostMapping(value = "/appAdd")
    public Result<String> add(@RequestBody CmDemandDemand cmDemandDemand) {
        String activityId = cmDemandDemand.getActivityId();
        CmDemandActivity activity = activityService.getById(activityId);
        Date startDate = activity.getStartDate();
        Date endDate = activity.getEndDate();
        Date demandStartDate = cmDemandDemand.getStartDate();
        Date demandEndDate = cmDemandDemand.getEndDate();
        // 判断当前时间是否在开始结束时间之内
      /*  if (!DateUtils.isCurrentTimeInRange(startDate, endDate)) {
            return Result.error("当前时间不在活动时间范围内！");
        }*/
        if (!DateUtils.isDemandWithinActivity(startDate, endDate, demandStartDate, demandEndDate)) {
            return Result.error("当前时间不在活动时间范围内！");
        }
        // todo
        // LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // cmDemandDemand.setPublisher(sysUser.getId());
        cmDemandDemand.setApprovalStatus("1");  // 待审核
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
    @IgnoreAuth
    @ApiOperation(value="app意向申请", notes="app意向申请")
    @PostMapping(value = "/appApply")
    public Result<String> appApply(@RequestBody CmDemandSupplier cmDemandSupplier) {
        return supplierService.appApply(cmDemandSupplier);
    }

}
