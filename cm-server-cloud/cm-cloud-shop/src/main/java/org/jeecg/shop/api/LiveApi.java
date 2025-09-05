package org.jeecg.shop.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@Api(tags="4. 生活服务API")
@RequestMapping("/liveApi")
public class LiveApi {

    @Autowired
    private ICmLiveOrdersService cmLiveOrdersService;
    @Autowired
    private ICmLiveOrdersServeService cmLiveOrdersServeService;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveStoreClerkService cmLiveStoreClerkService;
    @Autowired
    private ICmLiveServeService cmLiveServeService;
    @Autowired
    private ICmLiveServeTypeService cmLiveServeTypeService;
    @Autowired
    private ICmLiveServeItemService cmLiveServeItemService;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Autowired
    private ICmShopAppService cmShopAppService;


    @ApiOperation("查询服务类型列表")
    @GetMapping(value = "/queryLiveServeTypeList")
    public Result<IPage<CmLiveServeType>> queryLiveServeTypeList(CmLiveServeType cmLiveServeType, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        cmLiveServeType.setActiveStatus(ShopConstant.LIVE_ACTIVE_STATUS_QY);
        QueryWrapper<CmLiveServeType> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServeType, req.getParameterMap());
        Page<CmLiveServeType> page = new Page<CmLiveServeType>(pageNo, pageSize);
        IPage<CmLiveServeType> pageList = cmLiveServeTypeService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @ApiOperation("分页查询服务信息列表")
    @GetMapping(value = "/queryLiveServeList")
    public Result<IPage<CmLiveServe>> queryLiveServeList(@RequestParam("serveTypeId") String serveTypeId,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        IPage<CmLiveServe> result = new Page<>(pageNo, pageSize);
        Page<CmLiveServeItem> itemPage = cmLiveServeItemService.page(new Page<CmLiveServeItem>(pageNo, pageSize), new LambdaQueryWrapper<CmLiveServeItem>().eq(CmLiveServeItem::getServeTypeId,serveTypeId).eq(CmLiveServeItem::getActiveStatus,ShopConstant.LIVE_ACTIVE_STATUS_QY));
        if (!CollectionUtils.isEmpty(itemPage.getRecords())){
            Page<CmLiveServe> servePage = new Page<CmLiveServe>(pageNo, pageSize);
            List<String> itemIdList = itemPage.getRecords().stream().map(CmLiveServeItem::getId).collect(Collectors.toList());
            result = cmLiveServeService.page(servePage, new LambdaQueryWrapper<CmLiveServe>().in(CmLiveServe::getServeItemId,itemIdList).eq(CmLiveServe::getSaleStatus,ShopConstant.LIVE_SALE_STATUS_SJ));
            if(!CollectionUtils.isEmpty(result.getRecords())){
                for (CmLiveServe record : result.getRecords()) {
                    CmLiveServeItem serveItem = cmLiveServeItemService.getById(record.getServeItemId());
                    if (null != serveItem){
                        record.setServeItemImg(serveItem.getImg());
                    }
                }
            }
        }
        return Result.OK(result);
    }

    /**
     * 服务下单
     *
     * @param placeOrderVo 下单对象
     * @return
     */
    @RequestMapping(value = "/placeOrder", method = RequestMethod.POST)
    @ApiOperation("服务下单")
    public Result<String> placeOrder(@RequestBody PlaceOrderVo placeOrderVo) {
        return Result.ok(cmLiveOrdersService.placeOrder(placeOrderVo));
    }

    @RequestMapping(value = "/toPlaceOrder", method = RequestMethod.POST)
    @ApiOperation("去下单")
    public Result<JSONObject> toPlaceOrder(@RequestBody PlaceOrderVo placeOrderVo) {
        return Result.ok(cmLiveOrdersService.toPlaceOrder(placeOrderVo));
    }

    @ApiOperation(value="去支付")
    @GetMapping(value = "/toPay")
    public Result<Map<String, Object>> toPay(String orderId, String paySource) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        Map<String, Object> result = new HashMap<>();
        QueryWrapper<CmLiveOrders> queryWrapper = new QueryWrapper<CmLiveOrders>();
        queryWrapper.eq("id", orderId).eq("user_id", sysUser.getId());
        CmLiveOrders order = cmLiveOrdersService.getOne(queryWrapper);
        if (null == order){
            return Result.error("订单不存在");
        }
        result.put("payPrice", order.getRealPayAmount());
        result.put("balance", user.getBalance());
        //计算订单支付剩余时间
        Date payEndTime = stringToDate(order.getPayEndTime());
        Date createTime = new Date();
        long minutes = 0L;
        // 判断当前时间是否在付款截止之前
        if (createTime.before(payEndTime)) {
            minutes = calculateRemainingMinutes(createTime, payEndTime);
        }
        result.put("payEndTime", minutes);
        // 开启的支付类型
        result.put("payTypes", cmShopAppService.getPayType(paySource));
        return Result.ok(result);
    }

    public static Date stringToDate(String dateString) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(dateString);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //计算两个日期之间的剩余时间（分钟）
    public static long calculateRemainingMinutes(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        long differenceInMillis = endDate.getTime() - startDate.getTime();
        return differenceInMillis / (1000 * 60);
    }

    @ApiOperation(value="支付", notes="支付操作")
    @PostMapping(value = "/pay")
    public Result<Map<String, Object>> pay(@RequestBody OrderPayVo orderPayVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> map = cmLiveOrdersService.orderPay(orderPayVo, sysUser);
        // 订单类型
        map.put("orderType", OrderTypeEnum.MASTER.getValue());
        return Result.ok(map);
    }

    /**
     * 取消服务
     *
     * @return
     */
    @RequestMapping(value = "/cancel", method = RequestMethod.POST)
    public Result cancel(@RequestBody CancelServeOrderVo cancelServeOrderVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
        indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
        CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
        cmLiveOrdersServeService.cancelByProvider(cancelServeOrderVo, liveServeProvider.getId());
        return Result.ok("取消成功");
    }

    /**
     * 开始服务
     * @param serveStartVo
     * @return void
     * @author hanbin
     * @date 2024/9/27 16:16
     */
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

    /**
     * 完成服务
     * @return void
     * @author hanbin
     * @date 2024/9/27 16:16
     */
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

    @GetMapping(value = "/queryLiveServeByServiceId")
    @ApiOperation(value = "通过id查询服务信息")
    public Result<CmLiveServe> queryLiveServeByServiceId(@RequestParam("serviceId") String serviceId){
        return Result.OK(cmLiveServeService.getServiceInfoById(serviceId));
    }

    @GetMapping(value = "/queryHotServeItemList")
    @ApiOperation(value="热门服务列表")
    public Result<IPage<CmServeItemHot>> queryHotServeItemList(CmSupplierParam supplierParam) {
        return Result.OK(cmLiveServeService.queryHotServeItemList(supplierParam));
    }

}
