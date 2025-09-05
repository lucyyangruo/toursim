package org.jeecg.shop.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.OrderBuyParam;
import org.jeecg.shop.vo.OrderPayVo;
import org.jeecg.shop.vo.SupplierBuyVo;
import org.jeecg.shop.vo.TourismParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@Api(tags="2. 旅游API")
@RequestMapping("/tourismApi")
public class TourismApi {

    @Autowired
    private ICmShopTourismProductService cmShopTourismProductService;
    @Autowired
    private ICmShopTourismOrderService cmShopTourismOrderService;
    @Autowired
    private ICmShopAppService cmShopAppService;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Autowired
    private ICmShopCouponService cmShopCouponService;

    @GetMapping(value = "/queryTourismPageList")
    @ApiOperation(value="分页查询旅游列表", notes="分页查询旅游列表")
    public Result<IPage<CmShopTourismProduct>> queryTourismPageListForApp(CmShopTourismProduct cmShopTourismProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopTourismProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_SHTG);
        return Result.OK(cmShopTourismProductService.queryPageList(cmShopTourismProduct, pageNo,pageSize));
    }

    @GetMapping(value = "/queryTourismInfoById")
    @ApiOperation(value="通过id查询旅游详情", notes="通过id查询旅游详情")
    public Result<CmShopTourismProduct> queryTourismInfoByIdForApp(@RequestParam(name = "id",required = true) String id){
        CmShopTourismProduct result = cmShopTourismProductService.queryTourismInfoByIdForApp(id);
        if (null == result) {
            return Result.error("旅游信息为空!");
        }
        return Result.OK(result);
    }

    @PostMapping(value = "/buy")
    @ApiOperation(value="buy", notes="buy")
    public Result<String> buy(@RequestBody JSONObject jsonObject) {
        List<String> orderIds  = cmShopTourismOrderService.saveShopTourismOrder(jsonObject);
        return Result.OK(orderIds.stream().collect(Collectors.joining(",")));
    }

    @PostMapping(value = "/toBuy")
    @ApiOperation(value="toBuy", notes="toBuy")
    public Result<JSONObject> toBuy(@RequestBody JSONObject jsonObject){
        TourismParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), TourismParam.class);
        List<SupplierBuyVo> supplierData = cmShopTourismProductService.queryOrderProductListByNow(orderBuyParam);
        JSONObject result = cmShopTourismOrderService.settlement(supplierData, orderBuyParam);
        return Result.ok(result);
    }

    @ApiOperation(value="pay", notes="pay")
    @PostMapping(value = "/pay")
    public Result<Map<String, Object>> shopOrderPay(@RequestBody OrderPayVo orderPayVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> map = cmShopTourismOrderService.shopTourismOrderPay(orderPayVo, sysUser);
        // 订单类型
        map.put("orderType", OrderTypeEnum.MASTER.getValue());
        return Result.ok(map);
    }

    @ApiOperation(value="toPay", notes="toPay")
    @GetMapping(value = "/toPay")
    public Result<Map<String, Object>> toshopOrderPay(String orderId, String paySource) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        Map<String, Object> result = new HashMap<>();
        List<CmShopTourismOrder> orderList = cmShopTourismOrderService.list(new LambdaQueryWrapper<CmShopTourismOrder>()
                .in(CmShopTourismOrder::getId, Arrays.asList(orderId.split(",")))
                .eq(CmShopTourismOrder::getUserId, user.getId())
                .eq(CmShopTourismOrder::getPayStatus,ShopConstant.PAY_STATUS_WFG)
                .eq(CmShopTourismOrder::getOrderStatus,ShopConstant.ORDER_STATUS_JXZ)
                .eq(CmShopTourismOrder::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (CollectionUtils.isEmpty(orderList)){
            throw new RuntimeException("订单不存在");
        }
        BigDecimal reduce = orderList.stream().map(CmShopTourismOrder::getPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("payPrice", reduce);
        result.put("balance", user.getBalance());
        //计算订单支付剩余时间
        Date payEndTime = stringToDate(orderList.get(0).getPayEndTime());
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

    @GetMapping(value = "/queryTourismCouponPageList")
    @ApiOperation(value="分页查询旅游优惠卷列表", notes="分页查询旅游优惠卷列表")
    public Result<IPage<CmShopCoupon>> queryTourismCouponPageList(CmShopCoupon cmShopCoupon, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        cmShopCoupon.setCouponCategory(ShopConstant.COUPON_CATEGORY_LYJ);
        cmShopCoupon.setShowCenter(ShopConstant.SHOW_CENTER_Y);
        cmShopCoupon.setSourceApp(true);
        Page<CmShopCoupon> page = new Page<CmShopCoupon>(pageNo, pageSize);
        IPage<CmShopCoupon> pageList = cmShopCouponService.queryPageList(page, cmShopCoupon);
        return Result.OK(pageList);
    }


}
