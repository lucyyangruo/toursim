package org.jeecg.shop.api;

import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.bouncycastle.crypto.digests.MD2Digest;
import org.bouncycastle.crypto.digests.MD5Digest;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderPayStatusEnum;
import org.jeecg.shop.enums.OrderStatusEnum;
import org.jeecg.shop.enums.OrderTypeEnum;
import org.jeecg.shop.params.CmMyOrderAppParam;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.params.CmUserDeliveryParam;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.jeecg.shop.constant.ShopConstant.ORDER_STATUS_JXZ;

@RestController
@Api(tags="1. 商诚API")
@RequestMapping("/shopApi")
public class ShopApi {

    @Autowired
    private ICmShopProductService cmShopProductService;
    @Autowired
    private ICmShopUserCartService cmShopUserCartService;
    @Autowired
    private ICmShopProductCategoryService cmShopProductCategoryService;
    @Autowired
    private ICmShopUserAddressService cmShopUserAddressService;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Autowired
    private ICmShopUserCouponService cmShopUserCouponService;
    @Autowired
    private ICmShopOrderService cmShopOrderService;
    @Autowired
    private ICmShopAppService cmShopAppService;
    @Autowired
    private ICmShopCouponService cmShopCouponService;
    @Autowired
    private ICmLiveOrdersService cmLiveOrdersService;
    @Autowired
    private ICmLiveServeService liveServeService;
    @Autowired
    private ICmShopOrderProductService orderProductService;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveOrdersServeService cmLiveOrdersServeService;
    @Autowired
    private ICmShopOrderRefundService cmShopOrderRefundService;
    @Autowired
    private ICmShopSupplierService supplierService;


    @GetMapping(value = "/queryShopPageList")
    @ApiOperation(value="分页查询商品列表", notes="分页查询商品列表")
    public Result<IPage<CmShopProduct>> queryShopPageListForApp(CmShopProduct cmShopProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_SP_FLAG);
        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
    }

    @GetMapping(value = "/queryWeekSpecialOfferShopList")
    @ApiOperation(value="分页查询本周特价商品列表", notes="分页查询本周特价商品列表")
    public Result<IPage<CmShopProduct>> queryWeekSpecialOfferShopList(CmShopProduct cmShopProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="4") Integer pageSize) {
        cmShopProduct.setProductSpecialOffer(ShopConstant.IS_PRODUCT_SPECIAL_OFFER_Y);
        cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_SP_FLAG);
        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
    }

    @GetMapping(value = "/queryHotShopList")
    @ApiOperation(value="分页查询热门推荐商品列表", notes="分页查询热门推荐商品列表")
    public Result<IPage<CmShopProduct>> queryHotShopList(CmShopProduct cmShopProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopProduct.setProductHot(ShopConstant.IS_PRODUCT_HOT_Y);
        cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_SP_FLAG);
        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
    }

    @GetMapping(value = "/queryShopInfoById")
    @ApiOperation(value="通过id查询商品详情", notes="通过id查询商品详情")
    public Result<CmShopProduct> queryShopInfoByIdForApp(@RequestParam(name = "id",required = true) String id){
        CmShopProduct result = cmShopProductService.queryShopOrRestaurantInfoByIdForApp(id);
        if (null == result) {
            return Result.error("商品信息为空!");
        }
        return Result.OK(result);
    }

    @GetMapping(value = "/queryMyCartList")
    @ApiOperation(value="查询我的购物车列表", notes="查询我的购物车列表")
    public Result<List<ProductCartVo>> queryMyCartList(){
        return Result.ok(cmShopUserCartService.queryMyCartList(ShopConstant.SHOP_CATEGORY_SP_FLAG));
    }

    @GetMapping(value = "/addCart")
    @ApiOperation(value="新增购物车", notes="新增购物车")
    public Result<JSONObject> addCart(@RequestParam("productId") String productId, @RequestParam("totalNum") Integer totalNum){
        boolean cart = cmShopUserCartService.addCart(productId, totalNum,ShopConstant.SHOP_CATEGORY_SP_FLAG);
        if(!cart){
            return Result.error("加入购物车失败");
        }
        Integer cartTotalNum = cmShopUserCartService.getTotalCartNum(productId);
        JSONObject jo = new JSONObject();
        jo.put("msg", "加入购物车成功");
        jo.put("data", cartTotalNum);
        return Result.ok(jo);
    }

    @PostMapping(value = "/addBatchCart")
    @ApiOperation(value="批量新增购物车", notes="批量新增购物车")
    public Result<?> addBatchCart(@RequestBody JSONArray jsonArray){
        Integer cartTotalNum = cmShopUserCartService.addBatchCart(jsonArray,ShopConstant.SHOP_CATEGORY_SP_FLAG);
        JSONObject jo = new JSONObject();
        jo.put("msg", "批量加入购物车成功");
        jo.put("data", cartTotalNum);
        return Result.ok(cartTotalNum);
    }

    @GetMapping(value = "/subCart")
    @ApiOperation(value="移除购物车", notes="移除购物车")
    public Result<String> subCart(@RequestParam("productId") String productId){
        Boolean cart = cmShopUserCartService.subCart(productId);
        if(!cart){
            return Result.error("移除购物车失败");
        }
        return Result.ok("移除购物车成功");
    }

    @GetMapping(value = "/delCart")
    @ApiOperation(value="删除购物车", notes="删除购物车")
    public Result<String> delCart(@RequestParam("cartIds") String[] cartIds){
        Boolean cart = cmShopUserCartService.delCart(cartIds);
        if(!cart){
            return Result.error("购物车商品删除失败");
        }
        return Result.ok("购物车商品删除成功");
    }

    @GetMapping(value = "/clearCart")
    @ApiOperation(value="清空购物车", notes="清空购物车")
    public Result<String> clearCart(){
        Boolean cart = cmShopUserCartService.clearCart(ShopConstant.CART_TYPE_SP_FLAG);
        if(!cart){
            return Result.error("清空失败");
        }
        return Result.ok("清空成功");
    }

    @GetMapping(value = "/queryTopCategoryList")
    @ApiOperation(value="查询商品分类一级数据", notes="查询商品分类一级数据")
    public Result<List<CategoryTree>> queryTopCategoryList(){
        List<CategoryTree> treeList = cmShopProductCategoryService.queryTopCategoryList(ShopConstant.SHOP_CATEGORY_SP_FLAG);
        return Result.ok(treeList);
    }

    @GetMapping(value = "/queryCategoryListById")
    @ApiOperation(value="通过id查询商品分类数据", notes="通过id查询商品分类数据")
    public Result<List<CategoryTree>> queryCategoryListById(@RequestParam("categoryId") String categoryId){
        List<CategoryTree> treeList = cmShopProductCategoryService.queryCategoryListById(categoryId,ShopConstant.SHOP_CATEGORY_SP_FLAG);
        return Result.ok(treeList);
    }

    @GetMapping(value = "/queryUserAddressList")
    @ApiOperation(value="查询我的收货地址列表", notes="查询我的收货地址列表")
    public Result<List<CmShopUserAddress>> queryUserAddressList(){
        return Result.ok(cmShopUserAddressService.queryUserAddressList());
    }

    @GetMapping(value = "/queryUserAddressById")
    @ApiOperation(value="查询id查询收货地址详情", notes="查询id查询收货地址详情")
    public Result<CmShopUserAddress> queryUserAddressById(@RequestParam("id")String id){
        CmShopUserAddress userAddress = cmShopUserAddressService.queryUserAddressById(id);
        if (oConvertUtils.isEmpty(userAddress)){
            return Result.error("未找到对应数据");
        }
        return Result.ok(userAddress);
    }

    @ApiOperation(value="新增或修改我的收货地址", notes="新增或修改我的收货地址")
    @PostMapping(value = "/addOrEditUserAddress")
    public Result<String> addUserAddress(@RequestBody JSONObject jsonObject){
        return cmShopUserAddressService.addOrEditUserAddress(jsonObject);
    }

    @ApiOperation(value="删除我的收货地址", notes="删除我的收货地址")
    @GetMapping(value = "/delUserAddress")
    public Result<String> delUserAddress(@RequestParam("addressId") String addressId){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)) {
            throw new RuntimeException("用户不存在");
        }
        boolean address = cmShopUserAddressService.removeById(addressId);
        if (!address){
            return Result.error("删除失败");
        }
        return Result.ok("删除成功");
    }

    @ApiOperation(value="批量删除我的收货地址", notes="批量删除我的收货地址")
    @GetMapping(value = "/deleteBatchUserAddress")
    public Result<String> deleteBatchUserAddress(@RequestParam("addressIds") String addressIds){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)) {
            throw new RuntimeException("用户不存在");
        }
        boolean address = cmShopUserAddressService.removeByIds(Arrays.asList(addressIds.split(",")));
        if (!address){
            return Result.error("删除失败");
        }
        return Result.ok("删除成功");
    }

    @GetMapping(value = "/queryMyCouponList")
    @ApiOperation(value="查询我的优惠卷列表", notes="查询我的优惠卷列表")
    public Result<List<CmShopUserCoupon>> queryMyCouponList(){
        return Result.ok(cmShopUserCouponService.queryMyCouponList());
    }

    @PostMapping(value = "/queryMyOrderList")
    @ApiOperation(value="查询我的订单（商品、餐饮、生活服务）")
    public Result<IPage<CmMyOrderAppVo>> queryMyOrderList(@RequestBody CmMyOrderAppParam param) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        param.setUserId(user.getId());
        param.setPageNo((param.getPageNo() - 1) * param.getPageSize());
        // 查询商品、餐饮、生活服务订单
        List<CmMyOrderAppVo> shopOrderList = cmShopOrderService.queryMyOrderList(param);
        Integer count = cmShopOrderService.queryMyOrderCount(param);
        if (oConvertUtils.isNotEmpty(shopOrderList)) {
            for (CmMyOrderAppVo orderVo : shopOrderList) {
                //生活服务订单信息
                if(ShopConstant.ORDER_FLAG_LIVE.equals(orderVo.getOrderFlag())){
                    List<CmShopOrderProduct> liveOrderProductList = new ArrayList<>();
                    CmLiveOrders liveOrders = cmLiveOrdersService.getById(orderVo.getId());
                    if (oConvertUtils.isNotEmpty(liveOrders)){
                        CmLiveServe liveServe = liveServeService.getServiceInfoById(liveOrders.getServeId());
                        if (oConvertUtils.isNotEmpty(liveServe)) {
                            CmShopOrderProduct liveOrderProduct = new CmShopOrderProduct();
                            liveOrderProduct.setOrderId(liveServe.getId());
                            liveOrderProduct.setImageId(liveServe.getServeItemImg());
                            liveOrderProduct.setProductName(liveServe.getServeItemName());
                            liveOrderProduct.setProductPrice(liveOrders.getPrice());
                            liveOrderProduct.setTotalNum(liveOrders.getPurNum());
                            liveOrderProduct.setTotalPrice(liveServe.getPrice());
                            liveOrderProductList.add(liveOrderProduct);
                        }
                    }
                    orderVo.setOrderProductList(liveOrderProductList);
                }else {
                    //商诚/餐饮订单信息
//                    String orderFlag = cmShopOrderService.queryShopOrderFlag(orderVo.getId());
//                    if (oConvertUtils.isNotEmpty(orderFlag)) {
//                        if (ShopConstant.ORDER_FLAG_SHOP.equals(orderFlag)){
//                            orderVo.setOrderLabel(ShopConstant.ORDER_LABEL_SHOP);
//                            orderVo.setOrderFlag(ShopConstant.ORDER_FLAG_SHOP);
//                        } else if (ShopConstant.ORDER_FLAG_RESTAURANT.equals(orderFlag)) {
//                            orderVo.setOrderLabel(ShopConstant.ORDER_LABEL_RESTAURANT);
//                            orderVo.setOrderFlag(ShopConstant.ORDER_FLAG_RESTAURANT);
//                        }
//                    }
                    orderVo.setOrderProductList(orderProductService.list(new LambdaQueryWrapper<CmShopOrderProduct>().eq(CmShopOrderProduct::getOrderId, orderVo.getId())));
                }
            }
        }
        IPage<CmMyOrderAppVo> resultList = new Page<>();
        resultList.setRecords(shopOrderList);
        resultList.setCurrent(param.getPageNo());
        resultList.setSize(param.getPageSize());
        resultList.setTotal(count);
        return Result.ok(resultList);
    }

    @GetMapping(value = "/queryMyOrderInfoById")
    @ApiOperation(value="通过id查询我的订单信息（商品、餐饮、生活服务）")
    public Result<CmShopOrder> queryMyOrderInfoById(@RequestParam("orderId") String orderId,@RequestParam("orderFlag")String orderFlag){
        CmShopOrder result = cmShopOrderService.queryMyOrderInfoById(orderId,orderFlag);
        if (null == result) {
            return Result.error("订单信息为空!");
        }
        TreeMap extraData = new TreeMap();
        extraData.put("appId","66384647e4b0148f4bb07829");
        extraData.put("mchNo","E249974037860");
        extraData.put("reqTime",new Date().getTime());
        extraData.put("version","1.0");
        extraData.put("amount",result.getOrderPrice().multiply(new BigDecimal(100)).stripTrailingZeros());
        extraData.put("mchOrderNo",result.getOrderNo());
        extraData.put("body","商品订单购买");
        extraData.put("payTypeInfo","YSF_PAY");
        extraData.put("signType","MD5");
        StringBuilder stringBuilder = new StringBuilder();
        extraData.forEach((key,value)->{
            stringBuilder.append(key+"="+value+"&");
        });
        stringBuilder.append("key=r7yu2j8f1bjtv9d57c47y8bpobwsfj6g8ywktyvkilj40uxjgxarrocvbue2lg4d6wciropth06c8k35pywtn085v7umo0f0qnk63m92c0z0xheqlncy73z1ofrxchwi");       ;
        System.out.println(stringBuilder.toString());
        extraData.put("sign", DigestUtil.md5Hex(stringBuilder.toString()).toUpperCase());
        result.setExtraData(extraData);
        return Result.OK(result);
    }


    @GetMapping(value = "/queryMyOrderListByIds")
    @ApiOperation(value="批量查询我的订单信息(已废弃)")
    public Result<JSONObject> queryMyOrderListByIds(@RequestParam("orderIds") String orderIds){
        JSONObject result = new JSONObject();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        //查询订单信息
        List<CmShopOrder> orderList = cmShopOrderService.queryMyOrderInfoByIds(Arrays.asList(orderIds.split(",")),ShopConstant.SHOP_CATEGORY_SP_FLAG);
        if (CollectionUtils.isEmpty(orderList)){
            throw new RuntimeException("订单不存在");
        }
        BigDecimal reduce = orderList.stream().map(CmShopOrder::getPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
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
        result.put("orderList", orderList);
        return Result.OK(result);
    }
    @GetMapping(value = "/queryPayStatement")
    @ApiOperation(value="查询订单支付结果")
    public Result<JSONObject> queryPayStatement(@RequestParam("orderId") String orderId){
        JSONObject result = new JSONObject();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        //查询订单信息
        CmShopOrder order = cmShopOrderService.getById(orderId);

        TreeMap extraData = new TreeMap();
        extraData.put("appId","66384647e4b0148f4bb07829");
        extraData.put("mchNo","E249974037860");
        extraData.put("reqTime",new Date().getTime());
        extraData.put("version","1.0");

        extraData.put("mchOrderNo",order.getOrderNo());
        extraData.put("busiType",1);

        extraData.put("signType","MD5");
        StringBuilder stringBuilder = new StringBuilder();
        extraData.forEach((key,value)->{
            stringBuilder.append(key+"="+value+"&");
        });
        stringBuilder.append("key=r7yu2j8f1bjtv9d57c47y8bpobwsfj6g8ywktyvkilj40uxjgxarrocvbue2lg4d6wciropth06c8k35pywtn085v7umo0f0qnk63m92c0z0xheqlncy73z1ofrxchwi");       ;
        System.out.println(stringBuilder.toString());
        extraData.put("sign", DigestUtil.md5Hex(stringBuilder.toString()).toUpperCase());
        if (OrderPayStatusEnum.PAY_SUCCESS.getStatus().equals(order.getPayStatus())){
            return Result.ok("支付成功");
        }

        String response = HttpUtil.post("https://tp.allinpay.com/pay/api/pay/query",extraData);

        JSONObject jsonObject = JSON.parseObject(response);
        if ("0".equals(jsonObject.get("code").toString())){
            JSONObject data = (JSONObject) jsonObject.get("data");
            Integer state = (Integer) data.get("state");
            if (state == 2){
                order.setOrderStatus(ORDER_STATUS_JXZ);
                order.setPayStatus(OrderPayStatusEnum.PAY_SUCCESS.getStatus());
                cmShopOrderService.updateById(order);
                return Result.OK("支付成功");
            }else{
                order.setOrderStatus(OrderStatusEnum.NO_PAY.getStatus());
                return Result.OK("未成功支付");
            }
        }else{
            return Result.OK("无法查询该订单");
        }


    }

    @GetMapping(value = "/queryOrderStatusType")
    @ApiOperation(value="查询订单状态列表", notes="查询订单状态列表")
    public Result<JSONArray> queryOrderStatusType(){
        return Result.ok(cmShopOrderService.queryOrderStatusType(ShopConstant.SHOP_CATEGORY_SP_FLAG));
    }

    @GetMapping(value="/receipt")
    @ApiOperation(value="商品收货", notes="商品收货")
    public Result confirmReceipt(@RequestParam(name = "orderId",required = true) String orderId){
        Boolean receipt = cmShopOrderService.receipt(orderId);
        if (!receipt){
            return Result.error("收货失败!");
        }
        return Result.OK("收货成功");
    }

    @GetMapping(value="/evaluate")
    @ApiOperation(value="商品评价", notes="商品评价")
    public Result evaluate(@RequestParam Map<String,Object> paramMap){
        Boolean evaluate = cmShopOrderService.evaluate(paramMap);
        if (!evaluate){
            return Result.error("评价失败!");
        }
        return Result.OK("评价成功");
    }

    @PostMapping(value = "/pay")
    @ApiOperation(value="pay", notes="pay")
    public Result<Map<String, Object>> shopOrderPay(@RequestBody OrderPayVo orderPayVo) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> map = cmShopOrderService.shopOrderPay(orderPayVo, sysUser);
        // 订单类型
        map.put("orderType", OrderTypeEnum.MASTER.getValue());
        return Result.ok(map);
    }

    @GetMapping(value = "/toPay")
    @ApiOperation(value="toPay", notes="toPay")
    public Result<Map<String, Object>> toShopOrderPay(@RequestParam("orderId") String orderId, @RequestParam("paySource") String paySource) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        Map<String, Object> result = new HashMap<>();
        List<CmShopOrder> orderList = cmShopOrderService.list(new LambdaQueryWrapper<CmShopOrder>()
                .in(CmShopOrder::getId, Arrays.asList(orderId.split(",")))
                .eq(CmShopOrder::getUserId, user.getId())
                .eq(CmShopOrder::getPayStatus,ShopConstant.PAY_STATUS_WFG)
                .eq(CmShopOrder::getOrderStatus, ORDER_STATUS_JXZ)
                .eq(CmShopOrder::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (CollectionUtils.isEmpty(orderList)){
            throw new RuntimeException("订单不存在");
        }
        BigDecimal reduce = orderList.stream().map(CmShopOrder::getPayPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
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

    @PostMapping(value = "/buy")
    @ApiOperation(value="buy", notes="buy")
    public Result<String> buy(@RequestBody JSONObject jsonObject) {
        jsonObject.put("cartType",ShopConstant.CART_TYPE_SP_FLAG);
        return Result.OK(cmShopOrderService.saveShopOrder(jsonObject));
    }

    @PostMapping(value = "/toBuy")
    @ApiOperation(value="toBuy", notes="toBuy")
    public Result<JSONObject> toBuy(@RequestBody JSONObject jsonObject){
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        orderBuyParam.setDelivery("0");
        orderBuyParam.setCouponCateGory(ShopConstant.COUPON_CATEGORY_GWJ);
        orderBuyParam.setCartType(ShopConstant.CART_TYPE_SP_FLAG);
        List<SupplierBuyVo> supplierData = cmShopProductService.queryOrderProductListByNow(orderBuyParam);
        JSONObject result = cmShopOrderService.settlement(supplierData, orderBuyParam);
        return Result.ok(result);
    }

    @PostMapping(value = "/toCart")
    @ApiOperation(value="toCart", notes="toCart")
    public Result<Map<String, Object>> toCart(@RequestBody JSONObject jsonObject){
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        orderBuyParam.setDelivery("0");
        orderBuyParam.setCouponCateGory(ShopConstant.COUPON_CATEGORY_GWJ);
        orderBuyParam.setCartType(ShopConstant.CART_TYPE_SP_FLAG);
        List<SupplierBuyVo> supplierData = cmShopProductService.queryOrderProductListByNow(orderBuyParam);
        JSONObject result = cmShopOrderService.settlement(supplierData, orderBuyParam);
        return Result.ok(result);
    }

    @PostMapping(value = "/cart")
    @ApiOperation(value="cart", notes="cart")
    public Result<Integer> cart(@RequestBody JSONObject jsonObject){
        jsonObject.put("cartType",ShopConstant.CART_TYPE_SP_FLAG);
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        String orderId = cmShopOrderService.saveShopOrder(jsonObject);
        // 移出购物车中已下单的商品
        cmShopUserCartService.clearAll(orderBuyParam.getCartIds());
        return Result.ok(orderId);
    }

    @GetMapping(value = "/queryShopCouponPageList")
    @ApiOperation(value="分页查询购物优惠卷列表", notes="分页查询购物优惠卷列表")
    public Result<IPage<CmShopCoupon>> queryShopCouponPageList(CmShopCoupon cmShopCoupon,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        cmShopCoupon.setShowCenter(ShopConstant.SHOW_CENTER_Y);
        cmShopCoupon.setCouponCategory(ShopConstant.COUPON_CATEGORY_GWJ);
        cmShopCoupon.setSourceApp(true);
        Page<CmShopCoupon> page = new Page<CmShopCoupon>(pageNo, pageSize);
        IPage<CmShopCoupon> pageList = cmShopCouponService.queryPageList(page, cmShopCoupon);
        return Result.OK(pageList);
    }

    @GetMapping(value = "/receive")
    @ApiOperation(value="领取优惠卷", notes="领取优惠卷")
    public Result<String> receive(@RequestParam("couponId") String couponId) {
        Boolean receive = cmShopUserCouponService.receive(couponId);
        if (!receive){
            return Result.error("领取失败！");
        }
        return Result.OK("领取成功！");
    }

    @GetMapping(value = "/cancelOrder")
    @ApiOperation(value = "取消订单（商品、餐饮、生活服务）")
    public Result<String> cancelOrder(@RequestParam("orderId") String orderId, @RequestParam("orderFlag") String orderFlag) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (ShopConstant.ORDER_FLAG_LIVE.equals(orderFlag)) {
            // 取消生活服务订单
            return cancelLiveOrder(orderId, sysUser);
        } else if (ShopConstant.ORDER_FLAG_SHOP.equals(orderFlag) || ShopConstant.ORDER_FLAG_RESTAURANT.equals(orderFlag)) {
            // 取消商诚或餐饮订单
            return cancelShopOrRestaurantOrder(orderId);
        } else {
            return Result.error("订单类型错误");
        }
    }


    private Result<String> cancelLiveOrder(String orderId, LoginUser sysUser) {
        CmLiveOrders liveOrders = cmLiveOrdersService.getById(orderId);
        if (oConvertUtils.isEmpty(liveOrders)) {
            return Result.error("订单不存在");
        }
        if (ShopConstant.LIVE_PAY_STATUS_WFG.equals(liveOrders.getPayStatus())) {
            //未支付订单
            cmLiveOrdersService.cancelFzfOrder(liveOrders.getId());
            return Result.ok("取消成功");
        } else if (ShopConstant.LIVE_PAY_STATUS_YFG.equals(liveOrders.getPayStatus())) {
            // 已支付订单
            return cancelPaidLiveOrder(liveOrders, sysUser);
        } else {
            return Result.error("未知错误");
        }
    }

    private Result<String> cancelPaidLiveOrder(CmLiveOrders liveOrders, LoginUser sysUser) {
        LambdaQueryWrapper<CmLiveServeProvider> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
        CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(queryWrapper);

        CancelServeOrderVo cancelServeOrderVo = new CancelServeOrderVo();
        cancelServeOrderVo.setServeId(liveOrders.getId());
        cmLiveOrdersServeService.cancelByProvider(cancelServeOrderVo, liveServeProvider != null ? liveServeProvider.getId() : "");
        return Result.ok("取消成功");
    }

    private Result<String> cancelShopOrRestaurantOrder(String orderId) {
        Boolean cancel = cmShopOrderService.cancelOrder(orderId);
        if (!cancel) {
            return Result.error("取消订单失败");
        }
        return Result.ok("取消订单成功");
    }

    @PostMapping(value = "/integrationPay")
    @ApiOperation(value="我的订单-支付（商品、餐饮、生活服务）")
    public Result<Map<String, Object>> integrationPay(@RequestBody OrderPayVo orderPayVo){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Map<String, Object> map = new HashMap<>();
        if (ShopConstant.ORDER_FLAG_LIVE.equals(orderPayVo.getOrderFlag())) {
            // 生活服务支付
            map = cmLiveOrdersService.orderPay(orderPayVo, sysUser);
            // 订单类型
            map.put("orderType", OrderTypeEnum.MASTER.getValue());
        } else if (ShopConstant.ORDER_FLAG_SHOP.equals(orderPayVo.getOrderFlag()) || ShopConstant.ORDER_FLAG_RESTAURANT.equals(orderPayVo.getOrderFlag())) {
            // 商诚或餐饮支付
            map = cmShopOrderService.shopOrderPay(orderPayVo, sysUser);
            // 订单类型
            map.put("orderType", OrderTypeEnum.MASTER.getValue());
        } else {
            return Result.error("订单类型错误");
        }
        return Result.ok(map);
    }

    @PostMapping(value = "/apply")
    @ApiOperation(value = "申请售后")
    public Result<String> apply(@RequestBody OrderRefundParam refundParam) {
        Boolean apply = cmShopOrderRefundService.applyOrderRefund((JSONObject) JSON.toJSON(refundParam));
        if(!apply){
            return Result.error("申请售后失败！");
        }
        return Result.OK("申请售后成功！");
    }

    @GetMapping(value = "/userDelivery")
    @ApiOperation(value = "售后-用户发货")
    public Result delivery(@Valid CmUserDeliveryParam userDeliveryParam){
        Boolean delivery = cmShopOrderRefundService.delivery(userDeliveryParam);
        if(!delivery){
            return Result.error("用户发货失败！");
        }
        return Result.OK("用户发货成功！");
    }

    @GetMapping(value = "/queryOrderRefundById")
    @ApiOperation(value = "售后单详情")
    public Result queryOrderRefundById(@RequestParam(name="refundById",required=true) String refundById) {
        OrderRefundDetail orderRefundDetail = cmShopOrderRefundService.queryOrderRefundById(refundById);
        if (oConvertUtils.isEmpty(orderRefundDetail)){
            return Result.error("售后信息为空！");
        }
        return Result.OK(orderRefundDetail);
    }

    @GetMapping(value = "/queryRefundList")
    @ApiOperation(value = "售后单列表")
    public Result<IPage<OrderRefundVo>> queryRefundList(CmShopOrderRefund cmShopOrderRefund, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopOrderRefund.setIsOrderRefundApp(true);
        return Result.OK(cmShopOrderRefundService.queryPageList(pageNo,pageSize, cmShopOrderRefund));
    }

    @GetMapping(value = "/cancelApply")
    @ApiOperation(value = "取消售后申请")
    public Result<String> cancelApply(@RequestParam(name="refundId") String refundId) {
        Boolean cancel = cmShopOrderRefundService.cancelApply(refundId);
        if (!cancel){
            return Result.error("取消失败！");
        }
        return Result.ok("取消成功！");
    }

    @GetMapping("/querySupplierListByType")
    @ApiOperation(value = "通过分类查询供应商信息")
    public Result<IPage<CmSupplierVo>> querySupplierListByType(CmSupplierParam supplierParam) {
        IPage<CmSupplierVo> supplierList = supplierService.querySupplierListByType(supplierParam);
        return Result.ok(supplierList);
    }

    @GetMapping("/querySupplierById")
    @ApiOperation(value = "通过供应商id查询详细信息")
    public Result<CmSupplierVo> querySupplierById(@RequestParam("supplierId") String supplierId,
                                                  @RequestParam("supplierType")String supplierType,
                                                  @RequestParam(name = "latitude",required = false)Double latitude,
                                                  @RequestParam(name = "longitude",required = false)Double longitude) {
        CmSupplierVo supplier = supplierService.querySupplierById(supplierId,supplierType,latitude,longitude);
        return Result.ok(supplier);
    }

}
