package org.jeecg.shop.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.params.*;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.CmSupplierVo;
import org.jeecg.shop.vo.OrderRefundDetail;
import org.jeecg.shop.vo.OrderRefundVo;
import org.jeecg.shop.vo.RefundApprovalParam;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@Api(tags = {"5. 商诚餐饮商户API"})
@RequestMapping("/shopSupplierApi")
public class ShopSupplierApi {

    @Autowired
    private ICmShopSupplierService cmShopSupplierService;
    @Autowired
    private ICmMainCategoryService cmMainCategoryService;
    @Autowired
    private ICmShopProductService cmShopProductService;
    @Autowired
    private ICmShopProductCategoryService cmShopProductCategoryService;
    @Autowired
    private ICmShopOrderService cmShopOrderService;
    @Autowired
    private ICmShopProductCommentService cmShopProductCommentService;
    @Autowired
    private ICmShopSupplierCapitalService cmShopSupplierCapitalService;
    @Autowired
    private ICmShopSupplierCashService cmShopSupplierCashService;
    @Autowired
    private ICmShopSupplierAccountService cmShopSupplierAccountService;
    @Autowired
    private ICmShopCouponService cmShopCouponService;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmShopProductSkuService productSkuService;
    @Autowired
    private ICmShopOrderAddressService orderAddressService;
    @Autowired
    private ICmShopOrderSettledService orderSettledService;
    @Autowired
    private ICmShopOrderRefundService cmShopOrderRefundService;

    @ApiOperation(value = "1. 商户入驻")
    @PostMapping(value = "/addShopSupplier")
    public Result<String> add(@RequestBody CmShopSupplierParam supplierParam) {
        Boolean supplierApp = cmShopSupplierService.addShopSupplierApp(supplierParam);
        if (!supplierApp) {
            return Result.error("入驻申请失败");
        }
        return Result.OK("入驻申请成功！");
    }

    @ApiOperation(value="1.1 经营类目")
    @GetMapping(value = "/querySupplierTypeList")
    public Result querySupplierTypeList() {
        return Result.OK(sysBaseAPI.querySysCategoryListById("1831577855654207489").getResult());
    }

    @ApiOperation(value="1.2 主营类别")
    @GetMapping(value = "/queryMainCategoryList")
    public Result<List<CmMainCategory>> queryMainCategoryList() {
        return Result.OK(cmMainCategoryService.list());
    }

    @ApiOperation(value="2. 入驻审核进度")
    @GetMapping(value = "/entryProgress")
    public Result<JSONObject> entryProgress() {
        JSONObject jsonObject = new JSONObject();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(supplier)) {
            return Result.error("未申请商户入驻");
        }
        Map<String, String> statusTypeMap = sysBaseAPI.queryDictItemsByCode("cm_shop_status").stream().collect(Collectors.toMap(DictModel::getValue, DictModel::getText));
        jsonObject = (JSONObject) JSON.toJSON(supplier);
        jsonObject.put("status_dictText", statusTypeMap.get(supplier.getStatus()));
        return Result.OK(jsonObject);
    }

    @PostMapping(value = "/addShopProduct")
    @ApiOperation(value = "20. 发布商品")
    public Result<String> addShopProduct(@Valid @RequestBody CmShopProductParam productParam) {
        initSupplierCheck();
        CmShopProductCategory category = cmShopProductCategoryService.getById(productParam.getCategoryId());
        if (null == category) {
            return Result.error("商品分类不存在");
        }
        CmShopProduct product = new CmShopProduct();
        CmShopProductSku shopSku = new CmShopProductSku();
        CmShopProductImage shopImage = new CmShopProductImage();
        BeanUtils.copyProperties(productParam, product);
        BeanUtils.copyProperties(productParam, shopSku);
        BeanUtils.copyProperties(productParam, shopImage);
        product.setShopSku(shopSku);
        product.setShopImage(shopImage);
        product.setIsVirtual(ShopConstant.SHOP_IS_VIRTUAL_SW);
        product.setSpecType(ShopConstant.SHOP_SPEC_TYPE_SINGLE);
        product.setProductPrice(new BigDecimal(0));
        product.setLinePrice(new BigDecimal(0));
        cmShopProductService.addCmShopProduct(product);
        return Result.OK("添加成功！");
    }

    private void initSupplierCheck() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (!(CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode()) || CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode()) || CommonConstant.ROLE_SHFW_SUPPLIER.equals(sysUser.getRoleCode()))) {
            throw new RuntimeException("非供应商用户，无法操作");
        }
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (null == supplier) {
            throw new RuntimeException("供应商不存在");
        }
    }

    @GetMapping(value = "/queryShopOrRestaurantTypeList")
    @ApiOperation(value = "20.1. 查询所属分类列表")
    public Result<List<CmShopProductCategory>> queryShopOrRestaurantTypeList(){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String type = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            type = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            type = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        return Result.ok(cmShopProductCategoryService.list(new LambdaQueryWrapper<CmShopProductCategory>().eq(CmShopProductCategory::getType, type)));
    }

    @GetMapping(value = "/queryShopProductList")
    @ApiOperation(value = "21. 商品列表")
    public Result<IPage<CmShopProduct>> queryShopProductList(CmShopProduct cmShopProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String categoryFlag = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            categoryFlag = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            categoryFlag = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        cmShopProduct.setCategoryFlag(categoryFlag);
        return Result.OK(cmShopProductService.querySupplierProductListApp(pageNo, pageSize, cmShopProduct));
    }

    @ApiOperation(value = "22. 上架商品")
    @GetMapping(value = "/openShelf")
    public Result<String> openShelf(@RequestParam("productId") String productId){
        CmShopProduct product = cmShopProductService.getById(productId);
        if (null == product) {
            return Result.error("商品不存在");
        }
        if (!ShopConstant.PRODUCT_STATUS_CKZ.equals(product.getProductStatus())){
            return Result.error("商品状态不为仓库中，无法上架");
        }
        product.setProductStatus(ShopConstant.PRODUCT_STATUS_XSZ);
        product.setApprovalFlag(ShopConstant.APPROVAL_FLAG_Y);
        cmShopProductService.updateByIdShopProduct(product);
        return Result.OK("上架成功！");
    }

    @ApiOperation(value = "23. 下架商品")
    @GetMapping(value = "/offShelf")
    public Result<String> offShelf(@RequestParam("productId") String productId){
        CmShopProduct product = cmShopProductService.getById(productId);
        if (null == product) {
            return Result.error("商品不存在");
        }
        if (!ShopConstant.PRODUCT_STATUS_XSZ.equals(product.getProductStatus())){
            return Result.error("商品状态不为销售中，无法下架");
        }
        product.setProductStatus(ShopConstant.PRODUCT_STATUS_CKZ);
        product.setApprovalFlag(ShopConstant.APPROVAL_FLAG_Y);
        cmShopProductService.updateByIdShopProduct(product);
        return Result.OK("下架成功！");
    }

    @GetMapping(value = "/queryShopOrRestaurantInfoById")
    @ApiOperation(value="24. 通过id查询商品/餐饮详情")
    public Result<CmShopProduct> queryShopOrRestaurantInfoById(@RequestParam(name = "id",required = true) String id){
        CmShopProduct result = cmShopProductService.queryShopOrRestaurantInfoByIdForApp(id);
        if (null == result) {
            return Result.error("未找到对应数据!");
        }
        return Result.OK(result);
    }

    @PostMapping(value = "/editShopProduct")
    @ApiOperation(value = "25. 编辑商品")
    public Result<String> editShopProduct(@Valid @RequestBody CmShopProductParam productParam) {
        initSupplierCheck();
        CmShopProduct sp = cmShopProductService.getById(productParam.getId());
        if (oConvertUtils.isEmpty(sp)){
            return Result.error("未找到对应数据");
        }
        CmShopProductCategory category = cmShopProductCategoryService.getById(productParam.getCategoryId());
        if (null == category) {
            return Result.error("所属分类不存在");
        }
        CmShopProduct product = new CmShopProduct();
        CmShopProductSku shopSku = new CmShopProductSku();
        CmShopProductImage shopImage = new CmShopProductImage();
        BeanUtils.copyProperties(productParam, product);
        BeanUtils.copyProperties(productParam, shopSku);
        BeanUtils.copyProperties(productParam, shopImage);
        product.setShopSku(shopSku);
        product.setShopImage(shopImage);
        product.setIsVirtual(ShopConstant.SHOP_IS_VIRTUAL_SW);
        product.setSpecType(ShopConstant.SHOP_SPEC_TYPE_SINGLE);
        product.setProductPrice(new BigDecimal(0));
        product.setLinePrice(new BigDecimal(0));
        cmShopProductService.updateByIdShopProduct(product);
        return Result.OK("修改成功！");
    }

    @GetMapping(value = "/editInventory")
    @ApiOperation(value = "26. 更新库存")
    public Result<String> editInventory(@RequestParam("id")String id,@RequestParam("stockNum")Integer stockNum) {
        initSupplierCheck();
        CmShopProduct sp = cmShopProductService.getById(id);
        if (oConvertUtils.isEmpty(sp)){
            return Result.error("未找到对应数据");
        }
        CmShopProductSku productSku = new CmShopProductSku();
        productSku.setStockNum(stockNum);
        boolean inventory = productSkuService.update(productSku, new LambdaQueryWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId, id));
        if (!inventory){
            return Result.error("库存修改失败");
        }
        return Result.OK("库存修改成功！");
    }

    @ApiOperation(value = "27. 批量删除商品")
    @DeleteMapping(value = "/deleteProductBatch")
    public Result<String> deleteProductBatch(@RequestParam(name="productIds",required=true) String productIds) {
        initSupplierCheck();
        boolean remove = this.cmShopProductService.removeByIds(Arrays.asList(productIds.split(",")));
        if (!remove){
            return Result.error("批量删除失败!");
        }
        return Result.OK("批量删除成功!");
    }

    @ApiOperation(value = "28. 删除商品")
    @DeleteMapping(value = "/deleteProduct")
    public Result<String> deleteProduct(@RequestParam(name="productId",required=true) String productId) {
        initSupplierCheck();
        boolean remove = cmShopProductService.removeById(productId);
        if (!remove){
            return Result.error("删除失败!");
        }
        return Result.OK("删除成功!");
    }

    @ApiOperation(value = "29. 批量下架商品")
    @GetMapping(value = "/offShelfBatch")
    @Transactional
    public Result<String> offShelfBatch(@RequestParam("productIds") String productIds){
        initSupplierCheck();
        List<String> productIdList = Arrays.asList(productIds.split(","));
        for (String productId : productIdList) {
            CmShopProduct product = cmShopProductService.getById(productId);
            if (null == product) {
                return Result.error("商品["+ productId +"]不存在");
            }
            if (!ShopConstant.PRODUCT_STATUS_XSZ.equals(product.getProductStatus())){
                return Result.error("商品[" + product.getProductName() + "]状态不为销售中，无法下架");
            }
            product.setProductStatus(ShopConstant.PRODUCT_STATUS_CKZ);
            product.setApprovalFlag(ShopConstant.APPROVAL_FLAG_Y);
            cmShopProductService.updateByIdShopProduct(product);
        }
        return Result.OK("批量下架成功！");
    }

    @ApiOperation(value = "30. 批量上架商品")
    @GetMapping(value = "/openShelfBatch")
    @Transactional
    public Result<String> openShelfBatch(@RequestParam("productIds") String productIds){
        initSupplierCheck();
        List<String> productIdList = Arrays.asList(productIds.split(","));
        for (String productId : productIdList) {
            CmShopProduct product = cmShopProductService.getById(productId);
            if (null == product) {
                return Result.error("商品[" + productId + "]不存在");
            }
            if (!ShopConstant.PRODUCT_STATUS_CKZ.equals(product.getProductStatus())){
                return Result.error("商品[" + product.getProductName() + "]状态不为仓库中，无法上架");
            }
            product.setProductStatus(ShopConstant.PRODUCT_STATUS_XSZ);
            product.setApprovalFlag(ShopConstant.APPROVAL_FLAG_Y);
            cmShopProductService.updateByIdShopProduct(product);
        }
        return Result.OK("批量上架成功！");
    }

    @ApiOperation(value = "52. 订单修改价格")
    @GetMapping(value = "/updateOrderPrice")
    public Result<String> updateOrderPrice(@RequestParam("orderId")String orderId,@RequestParam("updatePrice")BigDecimal updatePrice){
        Boolean update = cmShopOrderService.updateOrderPrice(orderId,updatePrice);
        if (!update){
            return Result.error("修改失败");
        }
        return Result.ok("修改成功");
    }

    @ApiOperation(value = "53. 订单备注")
    @GetMapping(value = "/addOrderRemark")
    public Result<String> addOrderRemark(@RequestParam("orderId")String orderId,@RequestParam("remark")String remark){
        Boolean save = cmShopOrderService.addOrderRemark(orderId,remark);
        if (!save){
            return Result.error("备注失败");
        }
        return Result.ok("备注成功");
    }

    @ApiOperation(value = "54. 订单修改地址")
    @PostMapping(value = "/updateOrderAddress")
    public Result<String> updateOrderAddress(@Valid @RequestBody CmShopOrderAddressParam orderAddressParam){
        CmShopOrder order = cmShopOrderService.getById(orderAddressParam.getOrderId());
        if (oConvertUtils.isEmpty(order)){
            return Result.error("订单不存在");
        }
        if (!ShopConstant.DELIVERY_STATUS_WFH.equals(order.getDeliveryStatus())){
            return Result.error("订单号" + order.getOrderNo() + "不满足修改地址条件");
        }
        CmShopOrderAddress orderAddress = new CmShopOrderAddress();
        BeanUtils.copyProperties(orderAddressParam,orderAddress);
        Boolean update = orderAddressService.updateById(orderAddress);
        if (!update){
            return Result.error("修改失败");
        }
        return Result.ok("修改成功");
    }

    @ApiOperation(value = "55. 订单地址信息")
    @GetMapping(value = "/queryOrderAddressByOrderId")
    public Result<CmShopOrderAddress> queryOrderAddressByOrderId(@RequestParam("orderId")String orderId){
        CmShopOrderAddress orderAddress = orderAddressService.getOne(new LambdaQueryWrapper<CmShopOrderAddress>().eq(CmShopOrderAddress::getOrderId, orderId));
        if (oConvertUtils.isEmpty(orderAddress)){
            return Result.error("订单地址不存在");
        }
        return Result.ok(orderAddress);
    }

    @ApiOperation(value = "56. 订单发货")
    @PostMapping(value = "/delivery")
    public Result<CmDeliveryParam> delivery(@Valid @RequestBody CmDeliveryParam deliveryParam){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String orderFlag = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            orderFlag = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            orderFlag = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        Map<String,Object> paramMap = new HashMap<>();
        paramMap.put("id",deliveryParam.getOrderId());
        paramMap.put("expressId",deliveryParam.getExpressId());
        paramMap.put("expressNo",deliveryParam.getExpressNo());
        paramMap.put("orderFlag",orderFlag);
        Boolean delivery = cmShopOrderService.delivery(paramMap);
        if (!delivery) {
            return Result.error("发货失败!");
        }
        return Result.OK("发货成功!");
    }

    @ApiOperation(value = "3. 营业状态--禁用")
    @GetMapping(value = "/supplierDisable")
    public Result<String> supplierDisable(@RequestParam("supplierId") String supplierId) {
        return updateSupplierStatus(supplierId, "3", "禁用");
    }

    @ApiOperation(value = "4. 营业状态--启用")
    @GetMapping(value = "/supplierEnable")
    public Result<String> supplierEnable(@RequestParam("supplierId") String supplierId) {
        return updateSupplierStatus(supplierId, "0", "启用");
    }

    private Result<String> updateSupplierStatus(String supplierId, String status, String operation) {
        CmShopSupplier supplier = cmShopSupplierService.getById(supplierId);
        if (null == supplier) {
            throw new RuntimeException("供应商不存在");
        }
        if (status.equals(supplier.getStatus())) {
            return Result.error(operation + "失败，供应商状态已为" + operation + "状态");
        }
        supplier.setStatus(status);
        Boolean updateResult = cmShopSupplierService.updateById(supplier);
        if (!updateResult) {
            return Result.error(operation + "失败");
        }
        return Result.OK(operation + "成功！");
    }

    @GetMapping(value = "/queryOrderList")
    @ApiOperation(value="50. 订单列表")
    public Result<IPage<CmShopOrder>> queryOrderList(CmShopOrder cmShopOrder, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String orderFlag = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            orderFlag = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            orderFlag = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        cmShopOrder.setOrderFlag(orderFlag);
        cmShopOrder.setSupplierId(sysUser.getId());
        return Result.ok(cmShopOrderService.queryPageList(pageNo, pageSize,cmShopOrder));
    }

    @GetMapping(value = "/queryOrderInfoBySupplierId")
    @ApiOperation(value="51. 订单信息")
    public Result<CmShopOrder> queryOrderInfoBySupplierId(@RequestParam("orderId") String orderId){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String orderFlag = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            orderFlag = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            orderFlag = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        CmShopOrder result = cmShopOrderService.queryMyOrderInfoById(orderId,orderFlag);
        if (null == result) {
            return Result.error("订单信息为空!");
        }
        return Result.OK(result);
    }


    @GetMapping(value = "/queryProductCommentList")
    @ApiOperation(value="31. 商品评价")
    public Result<IPage<CmShopProductComment>> queryProductCommentList(CmShopProductComment cmShopProductComment, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        cmShopProductComment.setSupplierId(sysUser.getId());
        QueryWrapper<CmShopProductComment> queryWrapper = QueryGenerator.initQueryWrapper(cmShopProductComment, req.getParameterMap());
        Page<CmShopProductComment> page = new Page<CmShopProductComment>(pageNo, pageSize);
        IPage<CmShopProductComment> pageList = cmShopProductCommentService.queryPageList(page, queryWrapper);
        return Result.OK(pageList);
    }

    @PostMapping(value = "/querySupplierCapitalList")
    @ApiOperation(value = "60. 收支记录")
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
    @ApiOperation(value = "61. 申请提现")
    public Result apply(@RequestParam("money") BigDecimal money,@RequestParam("payType") Integer payType){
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
    @ApiOperation(value = "62. 提现明细")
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
    @ApiOperation(value = "63. 新增提现信息")
    public Result<String> addSupplierCash(@Valid @RequestBody CmShopSupplierAccountParam accountParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        initSupplierCheck();
        CmShopSupplierAccount cmShopSupplierAccount = new CmShopSupplierAccount();
        BeanUtils.copyProperties(accountParam,cmShopSupplierAccount);
        cmShopSupplierAccount.setSupplierId(sysUser.getId());
        cmShopSupplierAccountService.save(cmShopSupplierAccount);
        return Result.OK("添加成功！");
    }

    @PostMapping(value = "/editSupplierCash")
    @ApiOperation(value = "64. 编辑提现信息")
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
    @ApiOperation(value = "65. 查询提现信息")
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

    @GetMapping(value = "/querySupplierCouponList")
    @ApiOperation(value = "80. 优惠券列表")
    public Result<IPage<CmShopCoupon>> querySupplierCouponList(CmShopCoupon cmShopCoupon, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String couponCategory = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            couponCategory = ShopConstant.COUPON_CATEGORY_GWJ;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            couponCategory = ShopConstant.COUPON_CATEGORY_CYJ;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        cmShopCoupon.setCouponCategory(couponCategory);
        cmShopCoupon.setSupplierId(sysUser.getId());
        Page<CmShopCoupon> page = new Page<CmShopCoupon>(pageNo, pageSize);
        IPage<CmShopCoupon> pageList = cmShopCouponService.queryPageList(page, cmShopCoupon);
        return Result.OK(pageList);
    }

    @PostMapping(value = "/addSupplierCoupon")
    @ApiOperation(value = "81. 添加优惠券")
    public Result<String> addSupplierCoupon(@Valid @RequestBody CmShopCouponParam couponParam) {
        initSupplierCheck();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String couponCategory = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            couponCategory = ShopConstant.COUPON_CATEGORY_GWJ;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            couponCategory = ShopConstant.COUPON_CATEGORY_CYJ;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        CmShopCoupon cmShopCoupon = new CmShopCoupon();
        BeanUtils.copyProperties(couponParam,cmShopCoupon);
        cmShopCoupon.setCouponCategory(couponCategory);
        cmShopCouponService.saveShopCoupon(cmShopCoupon);
        return Result.OK("添加成功！");
    }

    @GetMapping(value = "/settledList")
    @ApiOperation(value = "90. 店铺结算记录")
    public Result<IPage<CmShopOrderSettled>> queryPageList(@RequestParam(value = "settledTime",required = false)String settledTime,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,@RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        initSupplierCheck();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopOrderSettled cmShopOrderSettled = new CmShopOrderSettled();
        if (oConvertUtils.isNotEmpty(settledTime)) {
            cmShopOrderSettled.setSettledTime(settledTime);
        }
        cmShopOrderSettled.setSupplierId(sysUser.getId());
        return Result.OK(orderSettledService.queryPageList(pageNo, pageSize,cmShopOrderSettled));
    }

    @GetMapping(value = "/queryApplyList")
    @ApiOperation(value="100. 售后列表")
    public Result<IPage<OrderRefundVo>> queryApplyList(CmShopOrderRefund cmShopOrderRefund, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize){
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String orderFlag = "";
        if (CommonConstant.ROLE_SUPPLIER.equals(sysUser.getRoleCode())) {
            orderFlag = ShopConstant.SHOP_CATEGORY_SP_FLAG;
        } else if (CommonConstant.ROLE_CY_SUPPLIER.equals(sysUser.getRoleCode())){
            orderFlag = ShopConstant.SHOP_CATEGORY_CY_FLAG;
        } else {
            throw new RuntimeException("非供应商用户");
        }
        cmShopOrderRefund.setOrderRefundFlag(orderFlag);
        cmShopOrderRefund.setShopSupplierId(sysUser.getId());
        return Result.ok(cmShopOrderRefundService.queryPageList(pageNo,pageSize, cmShopOrderRefund));
    }

    @PostMapping(value = "/audit")
    @ApiOperation(value = "102. 售后审核")
    public Result audit(@RequestBody RefundApprovalParam approvalParam){
        Boolean audit = cmShopOrderRefundService.audit(approvalParam);
        if(!audit){
            return Result.error("审核提交失败！");
        }
        return Result.OK("审核提交成功！");
    }

    @GetMapping(value = "/queryOrderRefundById")
    @ApiOperation(value = "101. 售后详情")
    public Result queryOrderRefundById(@RequestParam(name="id",required=true) String id) {
        OrderRefundDetail orderRefundDetail = cmShopOrderRefundService.queryOrderRefundById(id);
        if (oConvertUtils.isEmpty(orderRefundDetail)){
            return Result.error("售后信息为空！");
        }
        return Result.OK(orderRefundDetail);
    }

    @ApiOperation(value = "商户收货")
    @PostMapping(value = "/receipt")
    public Result receipt(@RequestBody RefundApprovalParam refundApprovalParam){
        return cmShopOrderRefundService.receipt(refundApprovalParam);
    }

    @GetMapping("/queryLifeCircleSupplierList")
    @ApiOperation(value = "查询生活圈列表")
    public Result<IPage<CmSupplierVo>> queryLifeCircleSupplierList(CmSupplierParam supplierParam) {
        IPage<CmSupplierVo> supplierList = cmShopSupplierService.queryLifeCircleSupplierList(supplierParam);
        return Result.ok(supplierList);
    }

    @GetMapping("/queryLifeCircleSupplierById")
    @ApiOperation(value = "查询生活圈商户详情")
    public Result<CmSupplierVo> querySupplierById(CmSupplierParam supplierParam) {
        return Result.ok(cmShopSupplierService.queryLifeCircleSupplierById(supplierParam));
    }

}
