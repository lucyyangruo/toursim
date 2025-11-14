package org.jeecg.shop.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.utils.SettingUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 积分设置
 * @Author: jeecg-boot
 * @Date: 2024-08-28
 * @Version: V1.0
 */
@Api(tags = "积分设置")
@RestController
@RequestMapping("/shop/shopSetting")
@Slf4j
public class ShopSettingController {

    @Autowired
    private SettingUtils settingUtils;

    /**
     * 设置查询
     *
     * @return
     */
    @ApiOperation(value = "积分设置-分页列表查询", notes = "积分设置-分页列表查询")
    @GetMapping(value = "/list")
    public Result<JSONObject> queryPageList() {
        JSONObject vo = settingUtils.getSetting(SettingEnum.POINTS.getKey(), 0);
        return Result.OK(vo);
    }

    /**
     * 设置添加
     *
     * @return
     */
    @AutoLog(value = "积分设置-添加")
    @ApiOperation(value = "积分设置-添加", notes = "积分设置-添加")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody JSONObject jsonData, Long appId) {
        settingUtils.saveSetting(SettingEnum.POINTS.getKey(), jsonData, 0);
        return Result.OK("添加成功！");
    }

    /**
     * 平台设置查询
     *
     * @return
     */
    @ApiOperation(value = "平台设置-分页列表查询", notes = "平台设置-分页列表查询")
    @GetMapping(value = "/queryPtList")
    public Result<JSONObject> queryPtList() {
        JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(), 0);
        return Result.OK(vo);
    }

    /**
     * 平台设置
     *
     * @return
     */
    @AutoLog(value = "平台设置-添加")
    @ApiOperation(value = "平台设置-添加", notes = "平台设置-添加")
    @PostMapping(value = "/ptsz")
    public Result<String> ptsz(@RequestBody JSONObject jsonData, Long appId) {
        settingUtils.saveSetting(SettingEnum.STORE.getKey(), jsonData, 0);
        return Result.OK("添加成功！");
    }

    /**
     * 交易设置查询
     *
     * @return
     */
    @ApiOperation(value = "交易设置-分页列表查询", notes = "交易设置-分页列表查询")
    @GetMapping(value = "/queryTrade")
    public Result<JSONObject> queryTrade() {
        JSONObject vo = settingUtils.getSetting(SettingEnum.TRADE.getKey(), 0);
        return Result.OK(vo);
    }

    /**
     * 平台设置
     *
     * @return
     */
    @AutoLog(value = "交易设置-添加")
    @ApiOperation(value = "交易设置-添加", notes = "交易设置-添加")
    @PostMapping(value = "/trade")
    public Result<String> trade(@RequestBody JSONObject jsonData, Long appId) {
        settingUtils.saveSetting(SettingEnum.TRADE.getKey(), jsonData, 0);
        return Result.OK("添加成功！");
    }

    /**
     * 分账设置查询
     * @return
     */
    @GetMapping(value = "/queryDistribution")
    public Result<JSONObject> queryDistribution() {
        JSONObject vo = settingUtils.getSetting(SettingEnum.DISTRIBUTION.getKey(), 0);
        return Result.OK(vo);
    }

    /**
     * 分账设置
     * @return
     */
    @PostMapping(value = "/setDistribution")
    public Result<String> distribution(@RequestBody JSONObject jsonData, Long appId){
        settingUtils.saveSetting(SettingEnum.DISTRIBUTION.getKey(), jsonData, 0);
        return Result.OK("添加成功！");
    }
}
