package org.jeecg.demand.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.CommonUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.demand.entity.CmDemandDemandMarket;
import org.jeecg.demand.entity.CmDemandSupplier;
import org.jeecg.demand.entity.CmDemandSupplyMarket;
import org.jeecg.demand.service.ICmDemandDemandMarketService;
import org.jeecg.demand.service.ICmDemandSupplyMarketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
@RequestMapping("/demand/marketApi")
public class SupplyMarketApi {
    @Value(value="${jeecg.uploadType}")
    private String uploadType;
    @Resource
    private ICmDemandSupplyMarketService supplyMarketService;
    @Resource
    private ISysBaseAPI sysBaseAPI;

    @Resource
    private ICmDemandDemandMarketService cmDemandDemandMarketService;

    /**
     * app添加供应
     *
     */
    @ApiOperation(value="app供应市场-添加供应", notes="app供应市场-添加供应")
    // @RequiresPermissions("demand:cm_demand_supply_market:add")
    @PostMapping(value = "/appAdd")
    public Result<String> appAdd(@RequestBody CmDemandSupplyMarket cmDemandSupplyMarket) {
        return supplyMarketService.appSaveSupply(cmDemandSupplyMarket);
    }

    /**
     * app添加需求
     *
     */
    @ApiOperation(value="app供应市场-添加需求", notes="app供应市场-添加需求")
    // @RequiresPermissions("demand:cm_demand_supply_market:add")
    @PostMapping(value = "/appDemandAdd")
    public Result<String> appDemandAdd(@RequestBody CmDemandDemandMarket cmDemandDemandMarket) {
        return cmDemandDemandMarketService.appSaveSupply(cmDemandDemandMarket);
    }

    /**
     * 获取字典
     */
    @ApiOperation(value="app字典", notes="app字典")
    @GetMapping(value = "/getAppDictByCode")
    public Result<List<DictModel>> getAppDictByCode(String code) {
        return Result.ok(sysBaseAPI.queryDictItemsByCode(code));
    }

    /**
     * 文件上传
     */
    @ApiOperation(value="app文件上传", notes="app文件上传")
    @PostMapping(value = "/upload")
    public Result<?> upload(HttpServletRequest request, HttpServletResponse response) {
        Result<?> result = new Result<>();
        String savePath = "";
        String bizPath = request.getParameter("biz");

        //LOWCOD-2580 sys/common/upload接口存在任意文件上传漏洞
        if (oConvertUtils.isNotEmpty(bizPath)) {
            if(bizPath.contains(SymbolConstant.SPOT_SINGLE_SLASH) || bizPath.contains(SymbolConstant.SPOT_DOUBLE_BACKSLASH)){
                throw new JeecgBootException("上传目录bizPath，格式非法！");
            }
        }
        bizPath = "";

        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        // 获取上传文件对象
        MultipartFile file = multipartRequest.getFile("file");
        //update-begin-author:taoyan date:20200814 for:文件上传改造
        savePath = CommonUtils.upload(file, bizPath, uploadType);
        //update-end-author:taoyan date:20200814 for:文件上传改造
        if(oConvertUtils.isNotEmpty(savePath)){
            result.setMessage(savePath);
            result.setSuccess(true);
        }else {
            result.setMessage("上传失败！");
            result.setSuccess(false);
        }
        return result;
    }

    /**
     * 获取供应列表
     */
    @IgnoreAuth
    @ApiOperation(value="app供应列表", notes="app供应列表")
    @GetMapping(value = "/getSupplyList")
    public Result<IPage<CmDemandSupplyMarket>> getSupplyList(
            CmDemandSupplyMarket cmDemandSupplyMarket,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "supplyType") String supplyType,
            HttpServletRequest req
    ) {
        return supplyMarketService.getSupplyList(cmDemandSupplyMarket, pageNo, pageSize, supplyType);
    }

    /**
     * 获取供应详情
     */
    @IgnoreAuth
    @ApiOperation(value = "app获取供应详情", notes = "app获取供应详情")
    @GetMapping(value = "/getSupplyById")
    public Result<CmDemandSupplyMarket> getSupplyDetail(@RequestParam("id") String id) {
        return Result.ok(supplyMarketService.getSupplyDetail(id));
    }

    /**
     * app获取需求详情
     */
    @IgnoreAuth
    @ApiOperation(value = "app获取需求详情", notes = "app获取需求详情")
    @GetMapping(value = "/getDemandById")
    public Result<CmDemandDemandMarket> getDemandById(@RequestParam("id") String id) {
        return Result.ok(cmDemandDemandMarketService.getDemandDetail(id));
    }

    /**
     * app获取需求列表
     */
    @IgnoreAuth
    @ApiOperation(value="app需求列表", notes="app需求列表")
    @GetMapping(value = "/getDemandList")
    public Result<IPage<CmDemandDemandMarket>> getDemandList(
            CmDemandDemandMarket cmDemandSupplyMarket,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "supplyType") String supplyType,
            HttpServletRequest req
    ) {
        return cmDemandDemandMarketService.getAppDemandList(cmDemandSupplyMarket, pageNo, pageSize, supplyType);
    }
//    /**
//     * 个人中心我的供应
//     */
//    @ApiOperation(value="个人中心我的供应", notes="个人中心我的供应")
//    @GetMapping(value = "/getMineSupply")
//    public Result<IPage<CmDemandSupplyMarket>> getMineSupply(             CmDemandSupplyMarket cmDemandSupplyMarket,
//                                                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
//                                                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, String supplyType) {
//        return Result.OK(supplyMarketService.getMineSupply(cmDemandSupplyMarket, pageNo,pageSize,supplyType));
//    }


}
