package org.jeecg.common.shop.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.ServiceNameConstants;
import org.jeecg.common.shop.api.factory.ShopBaseAPIFallbackFactory;
import org.jeecg.common.system.vo.*;
import org.jeecg.common.system.vo.CmShopUserModel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 商城服务
 * @author hanbin
 * @date 2024/9/19 15:33
 */
@Component
@FeignClient(contextId = "shopRemoteApi", value = ServiceNameConstants.SERVICE_SHOP, fallbackFactory = ShopBaseAPIFallbackFactory.class)
public interface IShopBaseAPI {

    /**
     * 查询微信小程序设置信息
     * @param id
     * @return Result<CmShopAppWxModel>
     * @author hanbin
     * @date 2024/9/19 15:55
     */
    @GetMapping("/shop/cmShopAppWx/queryById")
    Result<CmShopAppWxModel> getAppWxInfoById(@RequestParam(name="id") String id);

    /**
     * 查询app用户信息
     * @param id 用户id
     * @return Result<CmShopAppWxModel>
     * @author hanbin
     * @date 2024/9/19 15:55
     */
    @GetMapping("/shop/cmShopUser/queryUnionId")
    Result<CmShopUserModel> getShopUserByUnionId(@RequestParam(name="id") String id);

    /**
     * 查询app用户信息
     * @param id 用户id
     * @return Result<CmShopAppWxModel>
     * @author hanbin
     * @date 2024/9/19 15:55
     */
    @GetMapping("/shop/cmShopUser/queryByopenId")
    Result<CmShopUserModel> getShopUserByopenId(@RequestParam(name="id") String id);

    /**
     * 查询app用户信息
     * @param id
     * @return Result<CmShopUserModel>
     * @author hanbin
     * @date 2024/9/19 17:30
     */
    @GetMapping("/shop/cmShopUser/queryById")
    Result<CmShopUserModel> getShopUserById(@RequestParam(name="id") String id);

    @PostMapping("/shop/cmShopUser/editShopUser")
    Result<String> editShopUser(@RequestBody CmShopUserModel shopUserModel);

    /**
     * 查询店员信息
     * @param id
     * @return Result<CmShopUserModel>
     * @author hanbin
     * @date 2024/9/19 17:30
     */
    @GetMapping("/shop/cmLiveServeProvider/queryByUserId")
    Result<CmLiveServeProviderModel> getSupplierIdById(@RequestParam(name="id") String id);

    /**
     * 新增app用户
     * @param shopUserModel
     * @return Result<CmShopUserModel>
     * @author hanbin
     * @date 2024/9/19 16:55
     */
    @PostMapping("/shop/cmShopUser/addShopUser")
    Result<String> addShopUser(@RequestBody CmShopUserModel shopUserModel);

    /**
     * 查询设置
     * @param
     * @return Result<String>
     * @author hanbin
     * @date 2024/9/19 17:19
     */
    @GetMapping("/shop/shopSetting/list")
    Result<JSONObject> getSetting();

    /**
     * 商诚订单(自动确认收货，订单结算)
     */
    @GetMapping("/shop/cmShopOrder/scheduled")
    void orderScheduledTask(@RequestParam String... parameter);

    @GetMapping("/shop/cmShopOrder/close")
    void orderCloseTask();

    @GetMapping("/shop/cmShopUser/queryShopUserByUserId")
    JSONObject queryShopUserByUserId(@RequestParam(name="userId") String userId);

    @GetMapping("/shop/cmShopSupplier/querySupplierUserById")
    JSONObject querySupplierUserById(@RequestParam(name="userId") String userId);

    @PostMapping(value = "/shop/cmShopSupplier/addSupplier")
    void addSupplier(@RequestBody JSONObject jsonObject);

    @PostMapping("/shop/cmShopUser/rechargeResultHandle")
    void rechargeResultHandle(@RequestBody RechargeNotifyBizVO bizData);
}
