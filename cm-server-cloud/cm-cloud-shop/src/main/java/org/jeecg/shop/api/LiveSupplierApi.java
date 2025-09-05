package org.jeecg.shop.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.params.*;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.AllocationVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Api(tags="6. 生活商户API")
@RequestMapping("/liveSupplierApi")
public class LiveSupplierApi {

    @Autowired
    private ICmLiveStoreService cmLiveStoreService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveWorkerCertificationAuditService cmLiveWorkerCertificationAuditService;
    @Autowired
    private ICmLiveServeTypeService cmLiveServeTypeService;
    @Autowired
    private ICmLiveServeItemService cmLiveServeItemService;
    @Autowired
    private ICmShopSupplierService cmShopSupplierService;
    @Autowired
    private ICmLiveStoreClerkService cmLiveStoreClerkService;
    @Autowired
    private ICmLiveServeService cmLiveServeService;
    @Autowired
    private ICmLiveOrdersService cmLiveOrdersService;
    @Autowired
    private ICmLiveOrdersServeService cmLiveOrdersServeService;
    @Autowired
    private ICmShopCouponService cmShopCouponService;
    @Autowired
    private ICmShopSupplierAccountService cmShopSupplierAccountService;
    @Autowired
    private ICmShopSupplierCashService cmShopSupplierCashService;
    @Autowired
    private ICmShopSupplierCapitalService cmShopSupplierCapitalService;


    @ApiOperation(value = "门店入驻")
    @PostMapping(value = "/addLiveSupplier")
    public Result<String> addLiveSupplier(@RequestBody CmLiveStoreParam liveStoreParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmLiveStore cmLiveStore = new CmLiveStore();
        BeanUtils.copyProperties(liveStoreParam,cmLiveStore);
        cmLiveStore.setShopSupplierId(sysUser.getId());
        cmLiveStore.setStatus(ShopConstant.STORE_STATUS_QY);
        if(StringUtils.isNotEmpty(cmLiveStore.getLinkman())){
            CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getById(cmLiveStore.getLinkman());
            if (null == liveServeProvider){
                return Result.error("服务人员不存在！");
            }
            sysBaseAPI.createDefaultRoleUser("storeUser",liveServeProvider.getCode(),"", "");
        }
        CmLiveStore storeName = cmLiveStoreService.getOne(new LambdaQueryWrapper<CmLiveStore>()
                .eq(CmLiveStore::getStoreName, cmLiveStore.getStoreName())
                .eq(CmLiveStore::getShopSupplierId,cmLiveStore.getShopSupplierId()));
        if (null != storeName){
            return Result.error("门店名称已存在！");
        }
        boolean save = cmLiveStoreService.save(cmLiveStore);
        if (!save){
            return Result.error("入驻失败！");
        }
        return Result.OK("入驻成功！");
    }

    @ApiOperation(value="服务人员认证---审批")
    @PostMapping(value = "/approve")
    public Result<String> approve(@Valid @RequestBody CmAuditParam auditParam) {
        CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit = cmLiveWorkerCertificationAuditService.getById(auditParam.getId());
        if (null == cmLiveWorkerCertificationAudit) {
            return Result.error("人员认证信息不存在!");
        }
        if (!Integer.valueOf(ShopConstant.AUDIT_STATUS_DSH).equals(cmLiveWorkerCertificationAudit.getAuditStatus())){
            return Result.error("人员认证信息不合法!");
        }
        cmLiveWorkerCertificationAudit.setSftg(auditParam.getSftg());
        if (ShopConstant.APPROVAL_STATUS_BTY.equals(auditParam.getSftg())) {
            if (oConvertUtils.isEmpty(auditParam.getRejectReason())){
                return Result.error("请填写驳回原因!");
            }
            cmLiveWorkerCertificationAudit.setRejectReason(auditParam.getRejectReason());
        }
        try {
            cmLiveWorkerCertificationAuditService.examine(cmLiveWorkerCertificationAudit);
        } catch (Exception e) {
            return Result.error("审批失败!");
        }
        return Result.OK("审批成功！");
    }

    @ApiOperation(value="查询服务类型列表")
    @GetMapping(value = "/queryServeTypeList")
    public Result<IPage<CmLiveServeType>> queryServeTypeList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        return Result.OK(cmLiveServeTypeService.page(new Page<CmLiveServeType>(pageNo, pageSize)));
    }

    @ApiOperation(value="查询服务类型列表--已上架")
    @GetMapping(value = "/queryServeTypeSJList")
    public Result<IPage<CmLiveServeType>> queryServeTypeSJList(@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        return Result.OK(cmLiveServeTypeService.page(new Page<CmLiveServeType>(pageNo, pageSize),new LambdaQueryWrapper<CmLiveServeType>().eq(CmLiveServeType::getActiveStatus,ShopConstant.LIVE_ACTIVE_STATUS_QY)));
    }

    @ApiOperation(value = "新增服务类型")
    @PostMapping(value = "/addServeType")
    public Result<String> add(@Valid @RequestBody CmLiveServeTypeParam serveTypeParam) {
        CmLiveServeType cmLiveServeType =new CmLiveServeType();
        BeanUtils.copyProperties(serveTypeParam,cmLiveServeType);
        cmLiveServeType.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_QY);
        boolean save = cmLiveServeTypeService.save(cmLiveServeType);
        if (!save){
            return Result.error("添加失败！");
        }
        return Result.OK("添加成功！");
    }

    @ApiOperation(value="添加/修改服务项目")
    @PostMapping(value = "/addOrEditServeItem")
    public Result<String> addServeItem(@Valid @RequestBody CmLiveServeItemParam serveItemParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (!sysUser.getRoleCode().contains("shfw_supplier")){
            return Result.error("非供应商用户，无法添加服务项目");
        }
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (null == supplier) {
            return Result.error("供应商不存在");
        }
        if (null != serveItemParam.getId()) {
            return updateServeItem(serveItemParam);
        } else {
            return saveServeItem(serveItemParam,sysUser.getId());
        }
    }

    private Result<String> updateServeItem(CmLiveServeItemParam serveItemParam) {
        CmLiveServeItem item = cmLiveServeItemService.getById(serveItemParam.getId());
        if (null == item) {
            return Result.error("服务项目不存在");
        }
        BeanUtils.copyProperties(serveItemParam,item);
        boolean edit = cmLiveServeItemService.updateById(item);
        if (!edit){
            return Result.error("修改失败！");
        }
        return Result.ok("修改成功!");
    }

    private Result<String> saveServeItem(CmLiveServeItemParam serveItemParam,String userId) {
        CmLiveServeItem cmLiveServeItem = new CmLiveServeItem();
        BeanUtils.copyProperties(serveItemParam,cmLiveServeItem);
        cmLiveServeItem.setSupplierId(userId);
        cmLiveServeItem.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_QY);
        boolean save = cmLiveServeItemService.save(cmLiveServeItem);
        if (!save){
            return Result.error("新增失败！");
        }
        return Result.ok("新增成功!");
    }

    @ApiOperation(value="服务项目---列表")
    @GetMapping(value = "/queryServeItemList")
    @PermissionData(pageComponent = "business/shfw/serviceList/CmLiveServeItemList")
    public Result<IPage<CmLiveServeItem>> queryServeItemList(CmLiveServeItem cmLiveServeItem, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        QueryWrapper<CmLiveServeItem> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServeItem, req.getParameterMap());
        Page<CmLiveServeItem> page = new Page<CmLiveServeItem>(pageNo, pageSize);
        IPage<CmLiveServeItem> pageList = cmLiveServeItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @ApiOperation(value="服务项目---列表(上架)")
    @GetMapping(value = "/queryServeItemSJList")
    @PermissionData(pageComponent = "business/shfw/serviceList/CmLiveServeItemList")
    public Result<IPage<CmLiveServeItem>> queryServeItemSJList(CmLiveServeItem cmLiveServeItem, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        cmLiveServeItem.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_QY);
        QueryWrapper<CmLiveServeItem> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServeItem, req.getParameterMap());
        Page<CmLiveServeItem> page = new Page<CmLiveServeItem>(pageNo, pageSize);
        IPage<CmLiveServeItem> pageList = cmLiveServeItemService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @ApiOperation(value = "服务项目--上架")
    @GetMapping(value = "/openShelf")
    public Result<String> openShelf(@RequestParam("serveItemId") String serveItemId){
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(serveItemId);
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        if (!ShopConstant.LIVE_ACTIVE_STATUS_JY.equals(serveItem.getActiveStatus())){
            return Result.error("服务项目状态不为已下架，无法上架");
        }
        serveItem.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_QY);
        cmLiveServeItemService.updateById(serveItem);
        return Result.OK("上架成功！");
    }

    @ApiOperation(value = "服务项目---下架")
    @GetMapping(value = "/offShelf")
    public Result<String> offShelf(@RequestParam("serveItemId") String serveItemId){
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(serveItemId);
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        if (!ShopConstant.LIVE_ACTIVE_STATUS_QY.equals(serveItem.getActiveStatus())){
            return Result.error("服务项目状态不为已上架，无法下架");
        }
        serveItem.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_JY);
        cmLiveServeItemService.updateById(serveItem);
        return Result.OK("下架成功！");
    }

    @ApiOperation(value = "服务项目---删除")
    @GetMapping(value = "/delServeItem")
    public Result<String> delServeItem(@RequestParam("serveItemId") String serveItemId){
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(serveItemId);
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        boolean remove = cmLiveServeItemService.removeById(serveItemId);
        if (!remove){
            return Result.error("删除失败！");
        }
        return Result.OK("删除成功！");
    }

    @PermissionData(pageComponent = "business/shop/liveService/cmLiveServeList")
    @ApiOperation(value="服务信息---列表")
    @GetMapping(value = "/queryServeList")
    public Result<IPage<CmLiveServe>> queryServeList(CmLiveServe cmLiveServe, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        QueryWrapper<CmLiveServe> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServe, req.getParameterMap());
        if (loginUser.getRoleCode().contains("storeUser")) {
            LambdaQueryWrapper<CmLiveStoreClerk> query = new LambdaQueryWrapper<>();
            query.inSql(CmLiveStoreClerk::getUserId, "SELECT id FROM cm_live_serve_provider WHERE user_id = '" + loginUser.getId() + "'");
            CmLiveStoreClerk cmLiveStoreClerk = cmLiveStoreClerkService.getOne(query);
            queryWrapper.eq("store_id",cmLiveStoreClerk.getStoreId());
        }
        Page<CmLiveServe> page = new Page<CmLiveServe>(pageNo, pageSize);
        IPage<CmLiveServe> pageList = cmLiveServeService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @ApiOperation(value="服务信息---添加")
    @PostMapping(value = "/addServe")
    public Result<String> addServe(@Valid @RequestBody CmLiveServeParam serveParam) {
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(serveParam.getServeItemId());
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        CmLiveServe cmLiveServe = new CmLiveServe();
        BeanUtils.copyProperties(serveParam,cmLiveServe);
        cmLiveServe.setDelFlag(CommonConstant.DEL_FLAG_0);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if(sysUser.getRoleCode().contains("shfw_supplier")){
            cmLiveServe.setShopSupplierId(sysUser.getId());
        }else if(sysUser.getRoleCode().contains("storeUser")){
            LambdaQueryWrapper<CmLiveStoreClerk> query = new LambdaQueryWrapper<>();
            query.inSql(CmLiveStoreClerk::getUserId, "SELECT id FROM cm_live_serve_provider WHERE user_id = '" + sysUser.getId() + "'");
            CmLiveStoreClerk cmLiveStoreClerk = cmLiveStoreClerkService.getOne(query);
            cmLiveServe.setStoreId(cmLiveStoreClerk.getStoreId());
            cmLiveServe.setShopSupplierId(cmLiveStoreClerk.getShopSupplierId());
        }else{
            throw new JeecgBootException("您不是商户或者门店负责人，无法添加服务信息");
        }
        boolean save = cmLiveServeService.save(cmLiveServe);
        if (!save){
            return Result.error("添加失败！");
        }
        return Result.OK("添加成功！");
    }

    @ApiOperation(value="服务信息---编辑")
    @PostMapping(value = "/editServe")
    public Result<String> editServe(@Valid @RequestBody CmLiveServe cmLiveServe) {
        CmLiveServe serve = cmLiveServeService.getById(cmLiveServe.getId());
        if (null == serve) {
            return Result.error("服务信息不存在");
        }
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(cmLiveServe.getServeItemId());
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        BeanUtils.copyProperties(cmLiveServe,serve);
        boolean edit = cmLiveServeService.updateById(serve);
        if (!edit){
            return Result.error("编辑失败！");
        }
        return Result.OK("编辑成功!");
    }

    @ApiOperation(value = "服务信息--上架")
    @GetMapping(value = "/serveSJ")
    public Result<String> serveSJ(@RequestParam("serveId") String serveId){
        CmLiveServe serve = cmLiveServeService.getById(serveId);
        if (null == serve) {
            return Result.error("服务信息不存在");
        }
        if (!ShopConstant.LIVE_SALE_STATUS_XJ.equals(serve.getSaleStatus()) && !ShopConstant.LIVE_SALE_STATUS_CG.equals(serve.getSaleStatus())){
            return Result.error("服务项目状态不为已下架或草稿，无法上架");
        }
        serve.setSaleStatus(ShopConstant.LIVE_SALE_STATUS_SJ);
        cmLiveServeService.updateById(serve);
        return Result.OK("上架成功！");
    }

    @ApiOperation(value = "服务信息---下架")
    @GetMapping(value = "/serveXJ")
    public Result<String> serveXJ(@RequestParam("serveId") String serveId){
        CmLiveServe serve = cmLiveServeService.getById(serveId);
        if (null == serve) {
            return Result.error("服务信息不存在");
        }
        if (!ShopConstant.LIVE_SALE_STATUS_SJ.equals(serve.getSaleStatus())){
            return Result.error("服务项目状态不为已上架，无法下架");
        }
        serve.setSaleStatus(ShopConstant.LIVE_SALE_STATUS_XJ);
        cmLiveServeService.updateById(serve);
        return Result.OK("下架成功！");
    }

    @ApiOperation(value = "服务信息---删除")
    @GetMapping(value = "/delServe")
    public Result<String> delServe(@RequestParam("serveId") String serveId){
        CmLiveServe serve = cmLiveServeService.getById(serveId);
        if (null == serve) {
            return Result.error("服务信息不存在");
        }
        boolean remove = cmLiveServeService.removeById(serveId);
        if (!remove){
            return Result.error("删除失败！");
        }
        return Result.OK("删除成功！");
    }

    @PermissionData(pageComponent = "business/shop/liveOrders/CmLiveOrdersList")
    @ApiOperation(value="查询订单列表")
    @GetMapping(value = "/queryLiveOrdersList")
    public Result<IPage<CmLiveOrders>> queryLiveOrdersList(CmLiveOrders cmLiveOrders, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        String userId = "";
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if(sysUser.getRoleCode().contains("shfw_supplier")){
            userId = sysUser.getId();
        }
        if(sysUser.getRoleCode().contains("storeUser")){
            LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
                    .eq(CmLiveServeProvider::getUserId, sysUser.getId());
            CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(query);
            userId = liveServeProvider.getSupplierId();
        }
        Page<CmLiveOrders> page = new Page<CmLiveOrders>(pageNo, pageSize);
        IPage<CmLiveOrders> pageList = cmLiveOrdersService.pageList(page, userId);
        return Result.OK(pageList);
    }

    @ApiOperation(value="订单详情")
    @GetMapping(value = "/queryOrdersServeByOrderId")
    public Result<CmLiveOrdersServe> queryOrdersServeByOrderId(@RequestParam(name="orderId",required=true) String orderId) {
        LambdaQueryWrapper<CmLiveOrdersServe> query = new LambdaQueryWrapper<>();
        query.eq(CmLiveOrdersServe::getOrdersId, orderId);
        CmLiveOrdersServe cmLiveOrdersServe = cmLiveOrdersServeService.getOne(query);
        if(cmLiveOrdersServe != null){
            CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(cmLiveOrdersServe.getInstitutionStaffId());
            cmLiveOrdersServe.setServeProviderName(cmLiveServeProvider.getName());
            LambdaQueryWrapper<CmLiveStore> query1 = new LambdaQueryWrapper<>();
            query1.inSql(CmLiveStore::getId, "SELECT store_id FROM cm_live_store_clerk WHERE user_id = '" + cmLiveServeProvider.getId() + "'");
            CmLiveStore cmLiveStore = cmLiveStoreService.getOne(query1);
            cmLiveOrdersServe.setStoreName(cmLiveStore.getStoreName());
            cmLiveOrdersServe.setStorePhone(cmLiveStore.getPhone());
        }
        if(cmLiveOrdersServe==null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(cmLiveOrdersServe);
    }

    @PostMapping(value = "/allocation")
    @ApiOperation(value = "人员分配")
    public Result allocation(@RequestBody AllocationVo allocationVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        cmLiveOrdersServeService.allocation(allocationVo.getSerceId(), sysUser.getId(), allocationVo.getServeUserId());
        return Result.ok("分配成功");
    }

    @PostMapping(value = "/querySupplierCapitalList")
    @ApiOperation(value = "商户---收支记录")
    public Result querySupplierCapitalList(@RequestBody JSONObject jsonObject){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplierInfo = cmShopSupplierService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(supplierInfo)) {
            throw new RuntimeException("供应商不存在");
        }
        jsonObject.put("supplierId", supplierInfo.getId());
        return Result.ok(cmShopSupplierCapitalService.getPageList(jsonObject));
    }

    @GetMapping(value = "/supplierApply")
    @ApiOperation(value = "商户---申请提现")
    public Result apply(@RequestParam("money") BigDecimal money, @RequestParam("payType") Integer payType){
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("money",money);
        paramMap.put("payType",payType);
        Boolean apply = cmShopSupplierCashService.apply(paramMap);
        if (!apply){
            Result.error("提现失败");
        }
        return Result.OK("提现成功");
    }

    @GetMapping(value = "/queryCashDetailsList")
    @ApiOperation(value = "商户---提现明细")
    public Result<IPage<CmShopSupplierCash>> queryCashDetailsList(CmShopSupplierCash cmShopSupplierCash, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        cmShopSupplierCash.setSupplierId(sysUser.getId());
        cmShopSupplierCash.setApplyStatus(ShopConstant.APPLY_STATUS_YDG);
        QueryWrapper<CmShopSupplierCash> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplierCash, req.getParameterMap());
        Page<CmShopSupplierCash> page = new Page<CmShopSupplierCash>(pageNo, pageSize);
        // 1、分页查询
        IPage<CmShopSupplierCash> pageList = cmShopSupplierCashService.page(page, queryWrapper);
        List<CmShopSupplierCash> pageListRecords = pageList.getRecords();
        // 2、查询账户信息
        if(pageListRecords!=null && pageListRecords.size()>0){
            for (CmShopSupplierCash pageListRecord : pageListRecords) {
                String supplierId = pageListRecord.getSupplierId();
                QueryWrapper<CmShopSupplierAccount> accountWrapper = new QueryWrapper<>();
                accountWrapper.eq("supplier_id", supplierId);
                CmShopSupplierAccount supplierAccount = cmShopSupplierAccountService.getOne(accountWrapper);
                pageListRecord.setSupplierAccount(supplierAccount);
            }
        }
        return Result.OK(pageList);
    }

    @PostMapping(value = "/addSupplierCash")
    @ApiOperation(value = "商户---新增提现信息")
    public Result<String> addSupplierCash(@Valid @RequestBody CmShopSupplierAccountParam accountParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (!sysUser.getRoleCode().contains("shfw_supplier")){
            throw new RuntimeException("非供应商用户，无法操作");
        }
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (null == supplier) {
            throw new RuntimeException("供应商不存在");
        }
        CmShopSupplierAccount cmShopSupplierAccount = new CmShopSupplierAccount();
        BeanUtils.copyProperties(accountParam,cmShopSupplierAccount);
        cmShopSupplierAccount.setSupplierId(sysUser.getId());
        cmShopSupplierAccountService.save(cmShopSupplierAccount);
        return Result.OK("添加成功！");
    }

    @PostMapping(value = "/editSupplierCash")
    @ApiOperation(value = "商户---编辑提现信息")
    public Result<String> editSupplierCash(@Valid @RequestBody CmShopSupplierAccountParam accountParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (null == accountParam.getId()){
            return Result.error("id不能为空");
        }
        CmShopSupplierAccount cmShopSupplierAccount = new CmShopSupplierAccount();
        BeanUtils.copyProperties(accountParam,cmShopSupplierAccount);
        cmShopSupplierAccount.setSupplierId(sysUser.getId());
        Boolean editSupplierAccount = cmShopSupplierAccountService.editSupplierAccount(cmShopSupplierAccount);
        if (!editSupplierAccount){
            return Result.error("修改失败!");
        }
        return Result.OK("修改成功!");
    }

    @GetMapping(value = "/querySupplierAccount")
    @ApiOperation(value = "商户---查询提现信息")
    public Result querySupplierAccount(){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (null == supplier) {
            throw new RuntimeException("供应商不存在");
        }
        CmShopSupplierAccount supplierAccount = cmShopSupplierAccountService.getOne(new LambdaQueryWrapper<CmShopSupplierAccount>()
                .eq(CmShopSupplierAccount::getSupplierId, supplier.getId())
                .eq(CmShopSupplierAccount::getDelFlag, CommonConstant.DEL_FLAG_0));
        return Result.OK(supplierAccount);
    }

    @PermissionData(pageComponent = "business/shop/product/CmShopCouponList")
    @GetMapping(value = "/querySupplierCouponList")
    @ApiOperation(value = "商户---优惠券列表")
    public Result<IPage<CmShopCoupon>> querySupplierCouponList(CmShopCoupon cmShopCoupon, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopCoupon.setCouponCategory(ShopConstant.COUPON_CATEGORY_FWJ);
        Page<CmShopCoupon> page = new Page<CmShopCoupon>(pageNo, pageSize);
        IPage<CmShopCoupon> pageList = cmShopCouponService.queryPageList(page, cmShopCoupon);
        return Result.OK(pageList);
    }

    @PostMapping(value = "/addSupplierCoupon")
    @ApiOperation(value = "商户---添加优惠券")
    public Result<String> addSupplierCoupon(@Valid @RequestBody CmShopCouponParam couponParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (!sysUser.getRoleCode().contains("shfw_supplier")){
            throw new RuntimeException("非供应商用户，无法操作");
        }
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (null == supplier) {
            throw new RuntimeException("供应商不存在");
        }
        CmShopCoupon cmShopCoupon = new CmShopCoupon();
        BeanUtils.copyProperties(couponParam,cmShopCoupon);
        cmShopCouponService.saveShopCoupon(cmShopCoupon);
        return Result.OK("添加成功！");
    }

    @ApiOperation(value = "服务项目--详情")
    @GetMapping(value = "/queryServeItemById")
    public Result<CmLiveServeItem> queryServeItemById(@RequestParam("serveItemId") String serveItemId){
        CmLiveServeItem serveItem = cmLiveServeItemService.getById(serveItemId);
        if (null == serveItem) {
            return Result.error("服务项目不存在");
        }
        return Result.OK(serveItem);
    }

}
