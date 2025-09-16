package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.IPageUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.ServeItemEnum;
import org.jeecg.shop.enums.ServeTypeEnum;
import org.jeecg.shop.mapper.CmShopSupplierMapper;
import org.jeecg.shop.params.CmShopSupplierParam;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.service.*;
import org.jeecg.common.util.GeoDistanceUtils;
import org.jeecg.shop.vo.CmServeItem;
import org.jeecg.shop.vo.CmStoreClerk;
import org.jeecg.shop.vo.CmSupplierRestaurantVo;
import org.jeecg.shop.vo.CmSupplierVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Service
public class CmShopSupplierServiceImpl extends ServiceImpl<CmShopSupplierMapper, CmShopSupplier> implements ICmShopSupplierService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private CmShopSupplierMapper cmShopSupplierMapper;
    @Autowired
    private ICmLiveServeItemService liveServeItemService;
    @Autowired
    private ICmLiveStoreClerkService cmLiveStoreClerkService;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Autowired
    private ICmLiveStoreService cmLiveStoreService;
    @Autowired
    private ICmShopProductCategoryService cmShopProductCategoryService;
    @Autowired
    private ICmShopProductService productService;
    @Autowired
    private ICmShopProductCommentService productCommentService;

    /**
     * 商户添加
     * @param jsonObject
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean add(JSONObject jsonObject) {
        CmShopSupplier supplier = JSON.parseObject(jsonObject.toJSONString(), CmShopSupplier.class);
        // 1、判断用户是否已存在
        String userIdByName = sysBaseAPI.getUserIdByName(supplier.getUsername());
        if (StringUtils.isNotBlank(userIdByName)) {
           throw new RuntimeException("用户已存在");
        }
        // 2、更新用户信息
        String s = sysBaseAPI.addUser(jsonObject);
        if (StringUtils.isBlank(s)) {
            throw new RuntimeException("用户创建失败");
        }
        supplier.setId(s);
        // 3、新增商户信息
        cmShopSupplierMapper.insert(supplier);
        return true;
    }

    /**
     * 提现驳回：解冻资金
     */
    @Override
    public Boolean backFreezeMoney(String supplierId, BigDecimal money) {
        CmShopSupplier cmShopSupplier = cmShopSupplierMapper.selectById(supplierId);
        cmShopSupplier.setFreezeMoney(cmShopSupplier.getFreezeMoney().subtract(money));
        cmShopSupplier.setMoney(cmShopSupplier.getMoney().add(money));
        return this.updateById(cmShopSupplier);
    }


    /**
     * 提现打款成功：累积提现金额
     */
    @Override
    public Boolean totalMoney(String supplierId, BigDecimal money) {
        CmShopSupplier supplier = this.getById(supplierId);
        supplier.setFreezeMoney(supplier.getFreezeMoney().subtract(money));
        supplier.setCashMoney(supplier.getCashMoney().add(money));
        return this.updateById(supplier);
    }

    @Override
    public Boolean freezeMoney(String supplierId, BigDecimal money) {
        CmShopSupplier supplier = getById(supplierId);
        supplier.setMoney(supplier.getMoney().subtract(money));
        supplier.setFreezeMoney(supplier.getFreezeMoney().add(money));
        return SqlHelper.retBool(baseMapper.updateById(supplier));
    }

    @Override
    public Boolean addShopSupplierApp(CmShopSupplierParam supplierParam) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = new CmShopSupplier();
        BeanUtils.copyProperties(supplierParam,supplier);
        supplier.setId(sysUser.getId());
        supplier.setDelFlag(CommonConstant.DEL_FLAG_0);
        supplier.setStatus("1");
        supplier.setUsername(sysUser.getUsername());
        return SqlHelper.retBool(cmShopSupplierMapper.insert(supplier));
    }

    @Override
    public IPage<CmSupplierVo> querySupplierListByType(CmSupplierParam supplierParam) {
        supplierParam.setPageNo((supplierParam.getPageNo() - 1) * supplierParam.getPageSize());
        List<CmSupplierVo> supplierList = cmShopSupplierMapper.querySupplierListByType(supplierParam);
        Integer supplierCount = cmShopSupplierMapper.querySupplierCountByType(supplierParam);
        if (!CollectionUtils.isEmpty(supplierList)){
            for (CmSupplierVo supplierVo : supplierList) {
                if (CommonConstant.SUPPLIER_SHWF_ROLE.equals(supplierVo.getSupplierType())){
                    //生活服务
                    List<CmServeItem> serveItemList = liveServeItemService.queryLiveServeList(null,supplierVo.getId());
                    supplierVo.setServeItemList(serveItemList);
                } else if (CommonConstant.SUPPLIER_SHWF_MD_ROLE.equals(supplierVo.getSupplierType())) {
                    //生活服务门店
                    List<CmServeItem> serveItemList = liveServeItemService.queryLiveServeList(supplierVo.getId(),null);
                    supplierVo.setServeItemList(serveItemList);
                } else if (CommonConstant.SUPPLIER_CY_ROLE.equals(supplierVo.getSupplierType())) {
                    //餐饮
                }
                if (oConvertUtils.isNotEmpty(supplierParam.getLongitude()) && oConvertUtils.isNotEmpty(supplierParam.getLatitude())){
                    if (oConvertUtils.isNotEmpty(supplierVo.getCoordinate())){
                        String[] coordinate = supplierVo.getCoordinate().split(",");
                        double distance = GeoDistanceUtils.distanceBetweenGcjAndBd(supplierParam.getLatitude(),supplierParam.getLongitude(), Double.valueOf(coordinate[1]), Double.valueOf(coordinate[0]));
                        supplierVo.setDistance(Math.round(distance * 10) / 10.0);
                    }
                }
            }
        }
        JSONObject jo = new JSONObject();
        jo.put(CommonConstant.PAGE_NO, supplierParam.getPageNo());
        jo.put(CommonConstant.PAGE_SIZE, supplierParam.getPageSize());
        jo.put(CommonConstant.COUNT, supplierCount);
        jo.put(CommonConstant.COLLECT, supplierList);
        return IPageUtil.conversionPageFromJson(jo, CmSupplierVo.class);
    }

    @Override
    public CmSupplierVo querySupplierById(String supplierId,String supplierType,Double latitude,Double longitude) {
        CmSupplierVo supplierVo = new CmSupplierVo();
        //生活服务
        if (CommonConstant.SUPPLIER_SHWF_ROLE.equals(supplierType)){
            CmShopSupplier cmShopSupplier = this.getById(supplierId);
            if (oConvertUtils.isEmpty(cmShopSupplier)){
                return supplierVo;
            }
            BeanUtils.copyProperties(cmShopSupplier,supplierVo);
            //门店店员
            List<CmLiveStoreClerk> storeClerkList = cmLiveStoreClerkService.list(new LambdaQueryWrapper<CmLiveStoreClerk>().eq(CmLiveStoreClerk::getShopSupplierId, cmShopSupplier.getId()));
            //服务项列表
            List<CmServeItem> serveItemList = liveServeItemService.queryLiveServeList(null,supplierId);
            if (!CollectionUtils.isEmpty(storeClerkList)){
                List<CmStoreClerk> scList = storeClerkList.stream().map(clerk -> {
                    CmStoreClerk cmStoreClerk = new CmStoreClerk();
                    CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getById(clerk.getUserId());
                    if (oConvertUtils.isNotEmpty(liveServeProvider)) {
                        cmStoreClerk.setAvatar(liveServeProvider.getAvatar());
                        cmStoreClerk.setRealName(liveServeProvider.getName());
                    }
                    return cmStoreClerk;
                }).collect(Collectors.toList());
                supplierVo.setStoreClerkList(scList);
            }
            supplierVo.setServeItemList(serveItemList);
            supplierVo.setServiceType_dictText(ServeTypeEnum.getName(supplierVo.getServiceType()));
        } else if (CommonConstant.SUPPLIER_SHWF_MD_ROLE.equals(supplierType)) {
            //生活服务门店
            CmLiveStore cmLiveStore = cmLiveStoreService.getById(supplierId);
            if (oConvertUtils.isEmpty(cmLiveStore)){
                return supplierVo;
            }
            CmShopSupplier cmShopSupplier = this.getById(cmLiveStore.getShopSupplierId());
            if (oConvertUtils.isEmpty(cmShopSupplier)){
                return supplierVo;
            }
            BeanUtils.copyProperties(cmShopSupplier,supplierVo);
            //门店店员
            List<CmLiveStoreClerk> storeClerkList = cmLiveStoreClerkService.list(new LambdaQueryWrapper<CmLiveStoreClerk>().eq(CmLiveStoreClerk::getStoreId, supplierId));
            //服务项列表
            List<CmServeItem> serveItemList = liveServeItemService.queryLiveServeList(supplierId,null);
            if (!CollectionUtils.isEmpty(storeClerkList)){
                List<CmStoreClerk> scList = storeClerkList.stream().map(clerk -> {
                    CmStoreClerk cmStoreClerk = new CmStoreClerk();
                    CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getById(clerk.getUserId());
                    if (oConvertUtils.isNotEmpty(liveServeProvider)) {
                        cmStoreClerk.setAvatar(liveServeProvider.getAvatar());
                        cmStoreClerk.setRealName(liveServeProvider.getName());
                    }
                    return cmStoreClerk;
                }).collect(Collectors.toList());
                supplierVo.setStoreClerkList(scList);
            }
            supplierVo.setServeItemList(serveItemList);
            supplierVo.setServiceType_dictText(ServeTypeEnum.getName(supplierVo.getServiceType()));
        } else if (CommonConstant.SUPPLIER_CY_ROLE.equals(supplierType)) {
            //餐饮
            CmSupplierRestaurantVo restaurantVo = new CmSupplierRestaurantVo();
            CmShopSupplier cmShopSupplier = this.getById(supplierId);
            if (oConvertUtils.isEmpty(cmShopSupplier)){
                return supplierVo;
            }
            BeanUtils.copyProperties(cmShopSupplier,supplierVo);
            //餐饮类型
            List<CategoryTree> treeList = cmShopProductCategoryService.queryRestaurantTypeList(ShopConstant.SHOP_CATEGORY_CY_FLAG);
            if (!CollectionUtils.isEmpty(treeList)){
                //餐饮列表
                CmShopProduct cmShopProduct = new CmShopProduct();
                cmShopProduct.setCategoryFlag(ShopConstant.SHOP_CATEGORY_CY_FLAG);
                cmShopProduct.setSupplierId(supplierId);
                cmShopProduct.setCategoryId(treeList.get(0).getId());
                List<CmShopProduct> productList = productService.queryPageList(1, 10, cmShopProduct).getRecords();
                //评价列表
                QueryWrapper<CmShopProductComment> wrapper = new QueryWrapper<>();
                wrapper.eq("supplier_id",supplierId);
                wrapper.orderByDesc("create_time");
                wrapper.last("limit 10");
                List<CmShopProductComment> commentList = productCommentService.list(wrapper);
                restaurantVo.setProductList(productList);
                restaurantVo.setCommentList(commentList);
            }
            restaurantVo.setTypeList(treeList);
            supplierVo.setRestaurantData(restaurantVo);
        }
        if (oConvertUtils.isNotEmpty(longitude) && oConvertUtils.isNotEmpty(latitude)){
            if (oConvertUtils.isNotEmpty(supplierVo.getCoordinate())){
                String[] coordinate = supplierVo.getCoordinate().split(",");
                double distance = GeoDistanceUtils.distanceBetweenGcjAndBd(latitude,longitude, Double.valueOf(coordinate[1]), Double.valueOf(coordinate[0]));
                supplierVo.setDistance(Math.round(distance * 10) / 10.0);
            }
        }
        return supplierVo;
    }

    @Override
    public Boolean addSupplier(JSONObject jsonObject) {
        CmShopSupplier supplier = JSON.parseObject(jsonObject.toJSONString(), CmShopSupplier.class);
        cmShopSupplierMapper.insert(supplier);
        return true;
    }
}
