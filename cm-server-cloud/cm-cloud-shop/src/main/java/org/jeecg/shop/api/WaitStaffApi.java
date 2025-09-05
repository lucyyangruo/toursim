package org.jeecg.shop.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.params.*;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.ServeFinishedVo;
import org.jeecg.shop.vo.ServeStartVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@Api(tags="7. 服务人员API")
@RequestMapping("/waitStaffApi")
public class WaitStaffApi {

    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveWorkerCertificationAuditService cmLiveWorkerCertificationAuditService;
    @Autowired
    private ICmLiveOrdersService cmLiveOrdersService;
    @Autowired
    private ICmLiveOrdersServeService cmLiveOrdersServeService;
    @Autowired
    private ICmLiveStoreService cmLiveStoreService;

    @ApiOperation(value="服务人员认证")
    @PostMapping(value = "/addWorkerCertification")
    public Result<String> addWorkerCertification(@Valid @RequestBody CmLiveWorkerCertificationAuditParam certificationAuditParam) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit = new CmLiveWorkerCertificationAudit();
        BeanUtils.copyProperties(certificationAuditParam,cmLiveWorkerCertificationAudit);
        if (loginUser.getRoleCode().contains("storeUser")) {
            LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
                    .eq(CmLiveServeProvider::getUserId, loginUser.getId());
            CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(query);
            cmLiveWorkerCertificationAudit.setSupplierId(liveServeProvider.getSupplierId());
        }else{
            cmLiveWorkerCertificationAudit.setSupplierId(loginUser.getId());
        }
        cmLiveWorkerCertificationAudit.setDelFlag(CommonConstant.DEL_FLAG_0);
        boolean save = cmLiveWorkerCertificationAuditService.save(cmLiveWorkerCertificationAudit);
        if (!save){
            return Result.error("添加失败！");
        }
        return Result.OK("添加成功！");
    }

    @ApiOperation(value="服务订单列表")
    @GetMapping(value = "/queryOrderServeList")
    public Result<IPage<CmLiveOrdersServe>> queryOrderServeList(CmLiveOrdersServe cmLiveOrdersServe, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<CmLiveOrdersServe> page = new Page<CmLiveOrdersServe>(pageNo, pageSize);
        CmLiveServeProvider provider = cmLiveServeProviderService.getOne(new LambdaQueryWrapper<CmLiveServeProvider>().eq(CmLiveServeProvider::getUserId, sysUser.getId()));
        if (null == provider){
            return Result.ok(page);
        }
        cmLiveOrdersServe.setInstitutionStaffId(provider.getId());
        if(StringUtils.isNotEmpty(cmLiveOrdersServe.getOrderNo())){
            LambdaQueryWrapper<CmLiveOrders> query = new LambdaQueryWrapper<>();
            query.like(CmLiveOrders::getOrderNo, cmLiveOrdersServe.getOrderNo());
            CmLiveOrders cmLiveOrders = cmLiveOrdersService.getOne(query);
            cmLiveOrdersServe.setOrdersId(cmLiveOrders.getId());
        }
        QueryWrapper<CmLiveOrdersServe> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveOrdersServe, req.getParameterMap());
        IPage<CmLiveOrdersServe> pageList = cmLiveOrdersServeService.page(page, queryWrapper);
        for(CmLiveOrdersServe liveOrdersServe : pageList.getRecords()){
            LambdaQueryWrapper<CmLiveOrders> query = new LambdaQueryWrapper<>();
            query.inSql(CmLiveOrders::getId, liveOrdersServe.getOrdersId());
            CmLiveOrders cmLiveOrders = cmLiveOrdersService.getOne(query);
            liveOrdersServe.setOrderNo(cmLiveOrders.getOrderNo());
            liveOrdersServe.setServeItemName(cmLiveOrders.getServeItemName());
            liveOrdersServe.setServeTypeName(cmLiveOrders.getServeTypeName());
            if(StringUtils.isNotEmpty(liveOrdersServe.getInstitutionStaffId())){
                CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(liveOrdersServe.getInstitutionStaffId());
                liveOrdersServe.setServeProviderName(cmLiveServeProvider.getName());
                LambdaQueryWrapper<CmLiveStore> query1 = new LambdaQueryWrapper<>();
                query1.inSql(CmLiveStore::getId, "SELECT store_id FROM cm_live_store_clerk WHERE user_id = '" + cmLiveServeProvider.getId() + "'");
                CmLiveStore cmLiveStore = cmLiveStoreService.getOne(query1);
                liveOrdersServe.setStoreName(cmLiveStore.getStoreName());
                liveOrdersServe.setStorePhone(cmLiveStore.getPhone());
            }
        }
        return Result.OK(pageList);
    }

    @ApiOperation(value="通过id查询订单信息")
    @GetMapping(value = "/queryOrderById")
    public Result<CmLiveOrders> queryById(@RequestParam("orderId") String orderId) {
        CmLiveOrders cmLiveOrders = cmLiveOrdersService.getById(orderId);
        if(cmLiveOrders==null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(cmLiveOrders);
    }

    @PostMapping("/start")
    @ApiOperation("机构端开始服务")
    public Result serveStart(@Validated @RequestBody ServeStartVo serveStartVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
        indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
        CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
        cmLiveOrdersServeService.serveStart(serveStartVo, liveServeProvider.getId());
        return Result.ok("操作成功");
    }

    @PostMapping("/finish")
    @ApiOperation("机构端完成服务")
    public Result finish(@RequestBody ServeFinishedVo serveFinishedVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
        indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
        CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
        cmLiveOrdersServeService.serveFinished(serveFinishedVo, liveServeProvider.getId());
        return Result.ok("操作成功");
    }

}
