package org.jeecg.shop.service.impl;
import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.enums.OrderSourceEnum;
import org.jeecg.shop.enums.SettingEnum;
import org.jeecg.shop.mapper.CmShopProductMapper;
import org.jeecg.shop.mapper.CmShopUserCartMapper;
import org.jeecg.shop.service.ICmShopProductCategoryService;
import org.jeecg.shop.service.ICmShopProductService;
import org.jeecg.shop.service.ICmShopUserCartService;
import org.jeecg.shop.utils.SettingUtils;
import org.jeecg.shop.vo.*;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.ObjectUtils;

import java.beans.Transient;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 商品记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
@Service
public class CmShopProductServiceImpl extends ServiceImpl<CmShopProductMapper, CmShopProduct> implements ICmShopProductService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private SettingUtils settingUtils;
    @Autowired
    private ICmShopProductCategoryService productCategoryService;
    @Autowired
    private CmShopUserCartMapper userCartMapper;

    BaseMapper<CmShopProduct> productMapper;
    BaseMapper<CmShopProductSku> productSkuMapper;
    BaseMapper<CmShopProductImage> productImageMapper;
    BaseMapper<CmShopProductCategory> categoryMapper;
    BaseMapper<CmShopSupplier> supplierMapper;

    @Override
    @Transient
    public void addCmShopProduct(CmShopProduct cmShopProduct) {

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(), 0);

        if (ShopConstant.AUDIT_Y.equals(vo.getString(ShopConstant.AUDIT_SETTING_KEY))){
            cmShopProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_DSH);
        }else {
            cmShopProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_SHTG);
        }

        cmShopProduct.setDelFlag(CommonConstant.DEL_FLAG_0.toString());
        cmShopProduct.setSupplierId(sysUser.getId());
        SqlHelper.retBool(productMapper.insert(cmShopProduct));
        CmShopProductSku productSku = cmShopProduct.getShopSku();

        if (oConvertUtils.isNotEmpty(productSku)){
            productSku.setProductId(cmShopProduct.getId());
            productSku.setDelFlag(CommonConstant.DEL_FLAG_0);
            SqlHelper.retBool(productSkuMapper.insert(productSku));
        }

        CmShopProductImage shopImage = cmShopProduct.getShopImage();
        if (oConvertUtils.isNotEmpty(shopImage)){
            shopImage.setProductId(cmShopProduct.getId());
            shopImage.setDelFlag(CommonConstant.DEL_FLAG_0);
            SqlHelper.retBool(productImageMapper.insert(shopImage));
        }

    }

    @Transient
    @Override
    public void updateByIdShopProduct(CmShopProduct cmShopProduct) {

        JSONObject vo = settingUtils.getSetting(SettingEnum.STORE.getKey(), 0);

        if (!ShopConstant.APPROVAL_FLAG_Y.equals(cmShopProduct.getApprovalFlag())){
            if (ShopConstant.EDIT_Y.equals(vo.getString(ShopConstant.EDIT_SETTING_KEY))){
                cmShopProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_DSH);
            }else {
                cmShopProduct.setAuditStatus(ShopConstant.AUDIT_STATUS_SHTG);
            }
        }

        updateById(cmShopProduct);
        CmShopProductSku productSku = cmShopProduct.getShopSku();

        if (oConvertUtils.isNotEmpty(productSku)){
            SqlHelper.retBool(productSkuMapper.update(productSku,new LambdaQueryWrapper<CmShopProductSku>().eq(CmShopProductSku::getProductId,cmShopProduct.getId())));
        }

        CmShopProductImage shopImage = cmShopProduct.getShopImage();
        if (oConvertUtils.isNotEmpty(shopImage)){
            SqlHelper.retBool(productImageMapper.update(shopImage,new LambdaQueryWrapper<CmShopProductImage>().eq(CmShopProductImage::getProductId,cmShopProduct.getId())));
        }
    }

    public List<CmShopProduct> querySelectList() {
        LambdaQueryWrapper<CmShopProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmShopProduct::getDelFlag, CommonConstant.DEL_FLAG_0);
        wrapper.eq(CmShopProduct::getProductStatus, ShopConstant.PRODUCT_STATUS_XSZ);
        wrapper.eq(CmShopProduct::getAuditStatus, ShopConstant.AUDIT_STATUS_SHTG);
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        wrapper.eq(CmShopProduct::getSupplierId, sysUser.getId());

        List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(ShopConstant.SHOP_CATEGORY_SP_FLAG);

        List<String> categoryIds = new ArrayList<>();
        if (!CollectionUtils.isEmpty(categoryTreeList)) {
            for (CategoryTree tree : categoryTreeList) {
                List<String> idList = productCategoryService.queryCategoryIdList(tree);
                categoryIds.addAll(idList);
            }
            wrapper.in(CmShopProduct::getCategoryId, categoryIds);
        }
        return list(wrapper);

    }

    @Override
    public IPage<CmShopProduct> queryPageList(Integer pageNo,Integer pageSize,CmShopProduct cmShopProduct) {

        Page<CmShopProduct> page = new Page<>(pageNo, pageSize);
        List<String> categoryIds = new ArrayList<>();
        QueryWrapper<CmShopProduct> wrapper = new QueryWrapper<>();
        wrapper.eq("del_flag",CommonConstant.DEL_FLAG_0);
        QueryGenerator.installAuthMplus(wrapper, CmShopProduct.class);

        if (oConvertUtils.isEmpty(cmShopProduct.getProductStatus()) && oConvertUtils.isEmpty(cmShopProduct.getAuditStatus())){
            wrapper.eq("product_status",ShopConstant.PRODUCT_STATUS_XSZ);
            wrapper.eq("audit_status",ShopConstant.AUDIT_STATUS_SHTG);
        }else {
            if (oConvertUtils.isNotEmpty(cmShopProduct.getProductStatus())){
                wrapper.eq("product_status",cmShopProduct.getProductStatus());
            }
            if (oConvertUtils.isNotEmpty(cmShopProduct.getAuditStatus())){
                wrapper.eq("audit_status",cmShopProduct.getAuditStatus());
            }
        }

        if (oConvertUtils.isNotEmpty(cmShopProduct.getProductName())){
            wrapper.like("product_name",cmShopProduct.getProductName());
        }

        //区分商品/餐饮数据
        List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(cmShopProduct.getCategoryFlag());

        if (oConvertUtils.isEmpty(cmShopProduct.getCategoryId())){
            if (!CollectionUtils.isEmpty(categoryTreeList)){
                for (CategoryTree tree : categoryTreeList) {
                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
                    categoryIds.addAll(idList);
                }
                wrapper.in("category_id",categoryIds);
            }else {
                wrapper.in("category_id","null");
            }
        }else {
            //餐饮分类条件
            if(ShopConstant.SHOP_CATEGORY_CY_FLAG.equals(cmShopProduct.getCategoryFlag())){
                wrapper.eq("category_id",cmShopProduct.getCategoryId());
            } else if (ShopConstant.SHOP_CATEGORY_SP_FLAG.equals(cmShopProduct.getCategoryFlag())) {
                //商品分类条件
//                List<String> categoryIdList= productCategoryService.queryCategoryListById(cmShopProduct.getCategoryId(),ShopConstant.SHOP_CATEGORY_SP_FLAG).stream().map(CategoryTree::getId).collect(Collectors.toList());
//                if (!CollectionUtils.isEmpty(categoryIdList)){
//                    wrapper.in("category_id",categoryIdList);
//                }else {
//                    wrapper.in("category_id","null");
//                }
                wrapper.eq("category_id",cmShopProduct.getCategoryId());
            }
        }

        if (oConvertUtils.isNotEmpty(cmShopProduct.getProductHot())){
            wrapper.eq("product_hot",cmShopProduct.getProductHot());
        }

        if (oConvertUtils.isNotEmpty(cmShopProduct.getProductSpecialOffer())){
            wrapper.eq("product_special_offer",cmShopProduct.getProductSpecialOffer());
        }
        wrapper.orderByAsc("product_sort");

        Page<CmShopProduct> productPage = page(page, wrapper);
        List<CmShopProduct> productList = productPage.getRecords();

        if (!CollectionUtils.isEmpty(productList)){

            List<String> productIdList = productList.stream().map(CmShopProduct::getId).collect(Collectors.toList());
            List<String> categoryIdList = productList.stream().map(CmShopProduct::getCategoryId).collect(Collectors.toList());

            Map<String, CmShopProductSku> productSkuMap = productSkuMapper.selectList(new LambdaQueryWrapper<CmShopProductSku>()
                    .in(CmShopProductSku::getProductId, productIdList)
                    .eq(CmShopProductSku::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopProductSku::getProductId, i -> i));

            Map<String, CmShopProductImage> productImageMap = productImageMapper.selectList(new LambdaQueryWrapper<CmShopProductImage>()
                    .in(CmShopProductImage::getProductId, productIdList)
                    .eq(CmShopProductImage::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopProductImage::getProductId, i -> i));

            Map<String, String> categoryMap = categoryMapper.selectList(new LambdaQueryWrapper<CmShopProductCategory>()
                    .in(CmShopProductCategory::getId, categoryIdList)
                    .eq(CmShopProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopProductCategory::getId, CmShopProductCategory::getName));

            for (CmShopProduct sp : productList) {
                sp.setShopSku(productSkuMap.get(sp.getId()));
                sp.setCategoryStr(categoryMap.get(sp.getCategoryId()));
                sp.setShopImage(productImageMap.get(sp.getId()));
                sp.setCategoryId(productCategoryService.getAncestorIds(sp.getCategoryId()));
            }

        }
        return productPage;
    }

    @Override
    public JSONArray getProductTypeList(String categoryFlag) {

        JSONArray result = new JSONArray();
        List<String> categoryIdList = new ArrayList<>();
        List<DictModel> productStatus = sysBaseAPI.getDictItems("cm_shop_product_status");
        List<DictModel> auditStatus = sysBaseAPI.getDictItems("audit_status");
        List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(categoryFlag);

        if (!CollectionUtils.isEmpty(categoryTreeList)) {
            for (CategoryTree tree : categoryTreeList) {
                List<String> idList = productCategoryService.queryCategoryIdList(tree);
                categoryIdList.addAll(idList);
            }
        }else {
            categoryIdList.add("null");
        }

        Map<String, String> productStatusNum = baseMapper.getProductStatusNum(categoryIdList,QueryGenerator.installAuthJdbc(CmShopProduct.class));
        for (DictModel st : productStatus) {
            JSONObject product = new JSONObject();
            product.put("label", st.getLabel());
            product.put("color", st.getColor());
            product.put("value", st.getValue());
            product.put("flag", "productStatus");
            if(!ObjectUtils.isEmpty(productStatusNum)){
                product.put("num",productStatusNum.get(st.getValue()));
            }else {
                product.put("num", 0);
            }
            result.add(product);
        }

        for (DictModel as : auditStatus) {
            JSONObject audit = new JSONObject();
            audit.put("label", as.getLabel());
            audit.put("color", as.getColor());
            audit.put("value", as.getValue());
            audit.put("flag", "auditStatus");
            if(!ObjectUtils.isEmpty(productStatusNum)){
                audit.put("num",productStatusNum.get(as.getValue()));
            }else {
                audit.put("num", 0);
            }
            result.add(audit);
        }

        return result;
    }

    @Override
    public CmShopProduct queryProductInfoById(String productId) {
        return baseMapper.queryProductInfoById(productId);
    }

    @Override
    public List<CmShopProduct> queryProductListByIds(List<String> productIdList) {
        return baseMapper.queryProductListByIds(productIdList);
    }

    private <T> BaseMapper<T> getMapper(Class<T> entityClass, SqlSessionTemplate sqlSession) {
        return SqlHelper.getMapper(entityClass, sqlSession);
    }

    public CmShopProductServiceImpl(SqlSessionTemplate sqlSession) {
        this.productMapper = getMapper(CmShopProduct.class, sqlSession);
        this.productSkuMapper = getMapper(CmShopProductSku.class, sqlSession);
        this.productImageMapper = getMapper(CmShopProductImage.class, sqlSession);
        this.categoryMapper = getMapper(CmShopProductCategory.class, sqlSession);
        this.supplierMapper = getMapper(CmShopSupplier.class, sqlSession);
    }

    @Override
    public List<SupplierBuyVo> queryOrderProductListByNow(OrderBuyParam masterOrderBuyParam) {

        List<String> productIdList = new ArrayList<>();
        String cartIds = masterOrderBuyParam.getCartIds();
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (oConvertUtils.isEmpty(masterOrderBuyParam.getDelivery())){
            throw new RuntimeException("发货类型为空");
        }

        if (oConvertUtils.isNotEmpty(cartIds)){
            productIdList = userCartMapper.selectList(new LambdaQueryWrapper<CmShopUserCart>()
                            .in(CmShopUserCart::getId,Arrays.asList(cartIds.split(",")))
                            .eq(CmShopUserCart::getCartType,masterOrderBuyParam.getCartType())).stream()
                    .map(CmShopUserCart::getProductId).collect(Collectors.toList());
        } else {
            if (oConvertUtils.isEmpty(masterOrderBuyParam.getProductId())){
                throw new RuntimeException("商品id为空");
            }
            if (oConvertUtils.isEmpty(masterOrderBuyParam.getProductNum())){
                throw new RuntimeException("商品数量为空");
            }
            productIdList.add(masterOrderBuyParam.getProductId());
        }

        List<SupplierBuyVo> list = new ArrayList<>();
        if (CollectionUtils.isEmpty(productIdList)){
            throw new RuntimeException("商品不存在");
        }
        List<CmShopProduct> shopProductList = baseMapper.queryProductListByIds(productIdList);
        if(CollectionUtils.isEmpty(shopProductList)){
            throw new RuntimeException("商品不存在");
        }

        for (CmShopProduct product : shopProductList) {
            ProductBuyVo vo = new ProductBuyVo();
            BeanUtils.copyProperties(product, vo);
            vo.setProductImage(product.getShopImage().getImageId());
            vo.setSpecSkuId(product.getShopSku().getSpecSkuId());

            // 购物车数据
            if (oConvertUtils.isNotEmpty(cartIds)){
                CmShopUserCart cart = userCartMapper.selectOne(new LambdaQueryWrapper<CmShopUserCart>()
                        .eq(CmShopUserCart::getProductId, product.getId())
                        .eq(CmShopUserCart::getUserId, sysUser.getId())
                        .eq(CmShopUserCart::getCartType,masterOrderBuyParam.getCartType())
                        .eq(CmShopUserCart::getDelFlag, CommonConstant.DEL_FLAG_0));
                if (oConvertUtils.isEmpty(cart)){
                    throw new RuntimeException("购物车数据不存在");
                }
                vo.setTotalNum(cart.getTotalNum());
            } else {
                vo.setTotalNum(masterOrderBuyParam.getProductNum());
            }

            vo.setProductPrice(product.getShopSku().getProductPrice());
            vo.setTotalPrice(vo.getProductPrice().multiply(BigDecimal.valueOf(vo.getTotalNum())));
            List<ProductBuyVo> productList = new ArrayList<>();
            productList.add(vo);

            // 转list兼容购物车
            SupplierBuyVo supplierBuyVo = new SupplierBuyVo();
            supplierBuyVo.setProductList(productList);
            CmShopSupplier supplier = supplierMapper.selectById(product.getSupplierId());
            if (oConvertUtils.isEmpty(supplier)){
                throw new RuntimeException("供应商不存在");
            }
            SupplierVo supplierVo = new SupplierVo();
            BeanUtils.copyProperties(supplier, supplierVo);
            supplierBuyVo.setSupplier(supplierVo);
            supplierBuyVo.setShopSupplierId(product.getSupplierId());
            list.add(supplierBuyVo);
        }

        return list;
    }

    @Override
    public CmShopProduct queryShopOrRestaurantInfoByIdForApp(String id) {
        CmShopProduct product = this.queryProductInfoById(id);
        if (oConvertUtils.isNotEmpty(product)){
            CmShopProductCategory category = categoryMapper.selectById(product.getCategoryId());
            CmShopSupplier supplier = supplierMapper.selectById(product.getSupplierId());
            if (oConvertUtils.isNotEmpty(supplier)){
                product.setSupplierInfo(supplier);
            }
            if (oConvertUtils.isNotEmpty(category)){
                product.setCategoryStr(category.getName());
            }
            product.setCategoryId(productCategoryService.getAncestorIds(product.getCategoryId()));
            // 浏览次数+1
            CmShopProduct sp = new CmShopProduct();
            Integer currentViewTimes = product.getViewTimes();
            if (oConvertUtils.isNotEmpty(currentViewTimes)) {
                currentViewTimes += 1;
            } else {
                currentViewTimes = 1;
            }
            sp.setId(product.getId());
            sp.setViewTimes(currentViewTimes);
            this.productMapper.updateById(sp);
        }
        return product;
    }

    @Override
    public List<CmShopProduct> queryProductListBySupplierId(String supplierId,Integer limit) {
        return baseMapper.queryProductListBySupplierId(supplierId,limit);
    }

    @Override
    public IPage<CmShopProduct> querySupplierProductListApp(Integer pageNo,Integer pageSize,CmShopProduct cmShopProduct) {
        JSONObject param = new JSONObject();
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Integer pn = (pageNo - 1) * pageSize;
        List<String> categoryIds = new ArrayList<>();

        if(oConvertUtils.isEmpty(cmShopProduct.getSupplierProductType())){
            throw new RuntimeException("类型不能为空");
        }

        if (oConvertUtils.isNotEmpty(cmShopProduct.getProductName())){
            param.put("productName",cmShopProduct.getProductName());
        }

        //区分商品/餐饮数据
        List<CategoryTree> categoryTreeList = productCategoryService.queryCategoryTreeList(cmShopProduct.getCategoryFlag());

        if (oConvertUtils.isEmpty(cmShopProduct.getCategoryId())){
            if (!CollectionUtils.isEmpty(categoryTreeList)){
                for (CategoryTree tree : categoryTreeList) {
                    List<String> idList = productCategoryService.queryCategoryIdList(tree);
                    categoryIds.addAll(idList);
                }
                param.put("categoryIdList",categoryIds);
            }else {
                param.put("categoryIdList","404");
            }
        }else {
            if(ShopConstant.SHOP_CATEGORY_CY_FLAG.equals(cmShopProduct.getCategoryFlag())){
                //餐饮分类条件
                param.put("categoryId",cmShopProduct.getCategoryId());
            } else if (ShopConstant.SHOP_CATEGORY_SP_FLAG.equals(cmShopProduct.getCategoryFlag())) {
                //商品分类条件
                param.put("categoryId",cmShopProduct.getCategoryId());
            }
        }
        param.put("pageNo",pn);
        param.put("pageSize",pageSize);
        param.put("supplierId",user.getId());
        param.put("supplierProductType",cmShopProduct.getSupplierProductType());
        List<CmShopProduct> productList = baseMapper.querySupplierProductListApp(param);
        Integer productCount = baseMapper.querySupplierProductCountApp(param);

        if (!CollectionUtils.isEmpty(productList)){
            List<String> categoryIdList = productList.stream().map(CmShopProduct::getCategoryId).collect(Collectors.toList());
            Map<String, String> categoryMap = categoryMapper.selectList(new LambdaQueryWrapper<CmShopProductCategory>()
                            .in(CmShopProductCategory::getId, categoryIdList)
                            .eq(CmShopProductCategory::getDelFlag, CommonConstant.DEL_FLAG_0))
                    .stream().collect(Collectors.toMap(CmShopProductCategory::getId, CmShopProductCategory::getName));
            for (CmShopProduct sp : productList) {
                sp.setCategoryStr(categoryMap.get(sp.getCategoryId()));
                sp.setCategoryId(productCategoryService.getAncestorIds(sp.getCategoryId()));
            }

        }
        IPage<CmShopProduct> resultList = new Page<>();
        resultList.setRecords(productList);
        resultList.setCurrent(pageNo);
        resultList.setSize(pn);
        resultList.setTotal(productCount);
        return resultList;
    }

}
