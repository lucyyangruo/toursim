package org.jeecg.shop.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@Api(tags="3. 餐饮API")
@RequestMapping("/restaurantApi")
public class RestaurantApi {

    @Autowired
    private ICmShopProductService cmShopProductService;
    @Autowired
    private ICmShopUserCartService cmShopUserCartService;
    @Autowired
    private ICmShopProductCategoryService cmShopProductCategoryService;
    @Autowired
    private ICmShopOrderService cmShopOrderService;

    @GetMapping(value = "/queryRestaurantPageList")
    @ApiOperation(value="分页查询食谱列表", notes="分页查询食谱列表")
    public Result<IPage<CmShopProduct>> queryRestaurantPageListForApp(CmShopProduct cmShopProduct,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_CY_FLAG);
        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
    }

    @GetMapping(value = "/queryRestaurantInfoById")
    @ApiOperation(value="通过id查询食谱详情", notes="通过id查询食谱详情")
    public Result<CmShopProduct> queryRestaurantInfoByIdForApp(@RequestParam(name = "id",required = true) String id){
        CmShopProduct result = cmShopProductService.queryShopOrRestaurantInfoByIdForApp(id);
        if (null == result) {
            return Result.error("食谱信息为空!");
        }
        return Result.OK(result);
    }

    @GetMapping(value = "/queryMyCartList")
    @ApiOperation(value="查询我的购物车列表", notes="查询我的购物车列表")
    public Result<List<ProductCartVo>> queryMyCartList(){
        return Result.ok(cmShopUserCartService.queryMyCartList(ShopConstant.SHOP_CATEGORY_CY_FLAG));
    }

    @GetMapping(value = "/addCart")
    @ApiOperation(value="新增购物车", notes="新增购物车")
    public Result<JSONObject> addCart(@RequestParam("productId") String productId, @RequestParam("totalNum") Integer totalNum){
        boolean cart = cmShopUserCartService.addCart(productId, totalNum,ShopConstant.SHOP_CATEGORY_CY_FLAG);
        if(!cart){
            return Result.error("加入购物车失败");
        }
        Integer cartTotalNum = cmShopUserCartService.getTotalCartNum(productId);
        JSONObject jo = new JSONObject();
        jo.put("msg", "加入购物车成功");
        jo.put("data", cartTotalNum);
        return Result.ok(jo);
    }

    @GetMapping(value = "/queryRestaurantTypeList")
    @ApiOperation(value="餐饮---类型")
    public Result<List<CategoryTree>> queryRestaurantTypeList(){
        List<CategoryTree> treeList = cmShopProductCategoryService.queryRestaurantTypeList(ShopConstant.SHOP_CATEGORY_CY_FLAG);
        return Result.ok(treeList);
    }

    @PostMapping(value = "/addBatchCart")
    @ApiOperation(value="批量新增购物车", notes="批量新增购物车")
    public Result<?> addBatchCart(@RequestBody JSONArray jsonArray){
        Integer cartTotalNum = cmShopUserCartService.addBatchCart(jsonArray,ShopConstant.SHOP_CATEGORY_CY_FLAG);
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
        Boolean cart = cmShopUserCartService.clearCart(ShopConstant.CART_TYPE_CY_FLAG);
        if(!cart){
            return Result.error("清空失败");
        }
        return Result.ok("清空成功");
    }

    @PostMapping(value = "/buy")
    @ApiOperation(value="buy", notes="buy")
    public Result<String> buy(@RequestBody JSONObject jsonObject) {
        jsonObject.put("cartType",ShopConstant.CART_TYPE_CY_FLAG);
        return Result.OK(cmShopOrderService.saveShopOrder(jsonObject));
    }

    @PostMapping(value = "/toBuy")
    @ApiOperation(value="toBuy", notes="toBuy")
    public Result<JSONObject> toBuy(@RequestBody JSONObject jsonObject){
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        orderBuyParam.setDelivery("0");
        orderBuyParam.setCouponCateGory(ShopConstant.COUPON_CATEGORY_CYJ);
        orderBuyParam.setCartType(ShopConstant.CART_TYPE_CY_FLAG);
        List<SupplierBuyVo> supplierData = cmShopProductService.queryOrderProductListByNow(orderBuyParam);
        JSONObject result = cmShopOrderService.settlement(supplierData, orderBuyParam);
        return Result.ok(result);
    }

    @PostMapping(value = "/toCart")
    @ApiOperation(value="toCart", notes="toCart")
    public Result<Map<String, Object>> toCart(@RequestBody JSONObject jsonObject){
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        orderBuyParam.setDelivery("0");
        orderBuyParam.setCouponCateGory(ShopConstant.COUPON_CATEGORY_CYJ);
        orderBuyParam.setCartType(ShopConstant.CART_TYPE_CY_FLAG);
        List<SupplierBuyVo> supplierData = cmShopProductService.queryOrderProductListByNow(orderBuyParam);
        JSONObject result = cmShopOrderService.settlement(supplierData, orderBuyParam);
        return Result.ok(result);
    }

    @PostMapping(value = "/cart")
    @ApiOperation(value="cart", notes="cart")
    public Result<Integer> cart(@RequestBody JSONObject jsonObject){
        jsonObject.put("cartType",ShopConstant.CART_TYPE_CY_FLAG);
        OrderBuyParam orderBuyParam = JSON.parseObject(jsonObject.toJSONString(), OrderBuyParam.class);
        String orderId = cmShopOrderService.saveShopOrder(jsonObject);
        // 移出购物车中已下单的商品
        cmShopUserCartService.clearAll(orderBuyParam.getCartIds());
        return Result.ok(orderId);
    }

//    @GetMapping(value = "/queryPeripheryRestaurantList")
//    @ApiOperation(value="分页查询周边美食列表", notes="分页查询周边美食列表")
//    public Result<IPage<CmShopProduct>> queryPeripheryRestaurantList(CmShopProduct cmShopProduct,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
//        cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_CY_FLAG);
//        cmShopProduct.setProductSpecialOffer(ShopConstant.IS_PRODUCT_SPECIAL_OFFER_Y);
//        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
//    }

}
