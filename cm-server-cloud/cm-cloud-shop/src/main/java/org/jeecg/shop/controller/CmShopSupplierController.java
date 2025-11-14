package org.jeecg.shop.controller;

import java.util.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.CmShopSupplier;
import org.jeecg.shop.service.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date: 2024-08-28
 * @Version: V1.0
 */
@Api(tags = "商户基本信息")
@RestController
@RequestMapping("/shop/cmShopSupplier")
@Slf4j
public class CmShopSupplierController extends JeecgController<CmShopSupplier, ICmShopSupplierService> {

    @Autowired
    private ICmShopSupplierService cmShopSupplierService;
    @Autowired
    private ICmShopOrderService orderService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmShopOrderRefundService orderRefundService;
    @Autowired
    private ICmShopSupplierCapitalService supplierCapitalService;

    /**
     * 分页列表查询
     *
     * @param cmShopSupplier
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "商户基本信息-分页列表查询")
    @ApiOperation(value = "商户基本信息-分页列表查询", notes = "商户基本信息-分页列表查询")
    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "business/shop/supplier/CmShopSupplierList")
    public Result<IPage<CmShopSupplier>> queryPageList(CmShopSupplier cmShopSupplier,
                                                       @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                       HttpServletRequest req) {
        QueryWrapper<CmShopSupplier> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplier, req.getParameterMap());
        Page<CmShopSupplier> page = new Page<CmShopSupplier>(pageNo, pageSize);
        IPage<CmShopSupplier> pageList = cmShopSupplierService.page(page, queryWrapper);
        // 遍历分页结果
        List<CmShopSupplier> records = pageList.getRecords();
        for (CmShopSupplier supplier : records) {
            String username = supplier.getUsername();
            if (StringUtils.isEmpty(username)) {
                throw new RuntimeException("商户用户名为空");
            }
            List<String> strings = sysBaseAPI.getRoleIdsByUsername(username);
//            supplier.setSelectedroles(strings);

            List<String> departParentIdsByUsername = sysBaseAPI.getDepartIdsByUsername(username);
            supplier.setSelecteddeparts(departParentIdsByUsername);
        }
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @return
     */
    @AutoLog(value = "商户基本信息-添加")
    @ApiOperation(value = "商户基本信息-添加", notes = "商户基本信息-添加")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody JSONObject jsonObject) {
        if (cmShopSupplierService.add(jsonObject)) {
            return Result.OK("添加成功！");
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 添加商户
     *
     * @return
     */
    @AutoLog(value = "商户基本信息-添加商户")
    @ApiOperation(value = "商户基本信息-添加商户", notes = "商户基本信息-添加商户")
    @PostMapping(value = "/addSupplier")
    public Result<String> addSupplier(@RequestBody JSONObject jsonObject) {
        if (cmShopSupplierService.addSupplier(jsonObject)) {
            return Result.OK("添加成功！");
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 编辑
     *
     * @return
     */
    @AutoLog(value = "商户基本信息-编辑")
    @ApiOperation(value = "商户基本信息-编辑", notes = "商户基本信息-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody JSONObject jsonObject) {
        CmShopSupplier cmShopSupplier = JSON.parseObject(jsonObject.toJSONString(), CmShopSupplier.class);
//        sysBaseAPI.editUser(jsonObject);
        cmShopSupplierService.updateById(cmShopSupplier);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "商户基本信息-通过id删除")
    @ApiOperation(value = "商户基本信息-通过id删除", notes = "商户基本信息-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        cmShopSupplierService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "商户基本信息-批量删除")
    @ApiOperation(value = "商户基本信息-批量删除", notes = "商户基本信息-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.cmShopSupplierService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "商户基本信息-通过id查询")
    @ApiOperation(value = "商户基本信息-通过id查询", notes = "商户基本信息-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<CmShopSupplier> queryById(@RequestParam(name = "id", required = true) String id) {
        CmShopSupplier cmShopSupplier = cmShopSupplierService.getById(id);
        if (cmShopSupplier == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(cmShopSupplier);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param cmShopSupplier
     */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopSupplier cmShopSupplier) {
        return super.exportXls(request, cmShopSupplier, CmShopSupplier.class, "商户基本信息");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopSupplier.class);
    }

    @PostMapping(value = "/cash")
    public Result<Map<String, Object>> cash(@RequestBody JSONObject jsonObject) {
        Map<String, Object> map = new HashMap<>();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplierInfo = cmShopSupplierService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(supplierInfo)) {
            throw new RuntimeException("供应商不存在");
        }
        JSONObject tjData = new JSONObject();
        //未结算订单金额
        tjData.put("nosettledMoney", orderService.getNoSettledMoney(supplierInfo.getId()));
		//已同意的退款
        tjData.put("refundMoney", orderRefundService.getRefundMoney(supplierInfo.getId()));
        map.put("tjData", tjData);
        map.put("supplier", supplierInfo);
        //供应商资金明细
        jsonObject.put("supplierId", supplierInfo.getId());
        map.put("cashList", supplierCapitalService.getPageList(jsonObject));
        //资金流动分类
        map.put("flowTypeList", supplierCapitalService.querySupplierFlowType(jsonObject));
        return Result.OK(map);
    }

    @PostMapping(value = "/supplierSh")
    @Transactional
    @RequiresPermissions("shop:cm_shop_supplier:sh")
    public Result<String> supplierSh(@RequestBody CmShopSupplier cmShopSupplier) {
        CmShopSupplier supplier = cmShopSupplierService.getById(cmShopSupplier.getId());
        if (oConvertUtils.isEmpty(supplier)){
            return Result.error("供应商不存在");
        }
        boolean update = cmShopSupplierService.updateById(cmShopSupplier);
        //审批通过赋值对应商户角色
        if ("0".equals(cmShopSupplier.getStatus())){
            sysBaseAPI.updateUserRoleToSupplier(supplier.getId(),supplier.getSupplierType());
        }
        if (!update){
            return Result.error("审核失败");
        }
        return Result.OK("审核成功");
    }

    @GetMapping(value = "/querySupplierUserById")
    public JSONObject querySupplierUserById(@RequestParam("userId")String userId){
        JSONObject jo = new JSONObject();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = cmShopSupplierService.getById(userId);
        if (oConvertUtils.isNotEmpty(supplier)){
            jo = (JSONObject) JSON.toJSON(supplier);
            //待结算金额
            jo.put("nosettledMoney", orderService.getNoSettledMoney(userId));
            //商户订单类型数量统计
            if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
                JSONObject orderTypeNum = orderService.querySupplierOrderStatusType(supplier.getId());
                orderTypeNum.put("treatRefund",orderRefundService.querySupplierRefundOrderStatusType(supplier.getId()));
                jo.put("orderTypeNum",orderTypeNum);
            } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
                jo.put("orderTypeNum",orderService.querySupplierOrderStatusType(supplier.getId()));
            }
        }
        return jo;
    }


    @GetMapping(value = "/querySupplierList")
    public Result<List<CmShopSupplier>> querySupplierList() {
        List<CmShopSupplier> list = cmShopSupplierService.list();
        return Result.OK(list);
    }

}
