package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.IPageUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.mapper.CmShopUserCartMapper;
import org.jeecg.shop.params.CmAddCartParam;
import org.jeecg.shop.service.ICmShopProductService;
import org.jeecg.shop.service.ICmShopUserCartService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecg.shop.service.IShopUserGradeService;
import org.jeecg.shop.vo.ProductCartVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 用户购物车
 * @Author: jeecg-boot
 * @Date:   2025-02-28
 * @Version: V1.0
 */
@Service
public class CmShopUserCartServiceImpl extends ServiceImpl<CmShopUserCartMapper, CmShopUserCart> implements ICmShopUserCartService {

    @Autowired
    private ICmShopProductService cmShopProductService;
    @Autowired
    private ICmShopUserService cmShopUserService;
    @Autowired
    private IShopUserGradeService shopUserGradeService;

    @Override
    public List<ProductCartVo> queryMyCartList(String categoryFlag) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<ProductCartVo> voList = new ArrayList<>();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            return voList;
        }
        LambdaQueryWrapper<CmShopUserCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CmShopUserCart::getUserId, user.getId());
        wrapper.eq(CmShopUserCart::getCartType,categoryFlag);
        wrapper.eq(CmShopUserCart::getDelFlag, CommonConstant.DEL_FLAG_0);
        List<CmShopUserCart> shopUserCartList = this.list(wrapper);
        if (!CollectionUtils.isEmpty(shopUserCartList)){
            for(int i=shopUserCartList.size()-1;i>=0;i--){
                CmShopUserCart cart = shopUserCartList.get(i);
                CmShopProduct product = cmShopProductService.queryProductInfoById(cart.getProductId());
                if (oConvertUtils.isNotEmpty(product)){
                    // 如果商品不存在或者已删除或下架、或者sku已删除/则删除购物车
                    if(oConvertUtils.isEmpty(product.getSpecType()) || CommonConstant.DEL_FLAG_1.toString().equals(product.getDelFlag()) || !ShopConstant.PRODUCT_STATUS_XSZ.equals(product.getProductStatus()) || oConvertUtils.isEmpty(product.getShopSku().getStockNum())){
                        shopUserCartList.remove(i);
                        this.removeById(cart.getId());
                    }
                    ProductCartVo productCartVo = new ProductCartVo();
                    BeanUtils.copyProperties(product, productCartVo);
                    productCartVo.setProductImage(product.getShopImage().getImageId());
                    productCartVo.setStockNum(product.getShopSku().getStockNum());
                    productCartVo.setSpecSkuId(product.getShopSku().getId());
                    productCartVo.setTotalNum(cart.getTotalNum());
                    productCartVo.setJoinPrice(cart.getJoinPrice());
                    productCartVo.setCartId(cart.getId());
                    productCartVo.setProductId(cart.getProductId());
                    this.setProductListGradeMoney(productCartVo, user);
                    voList.add(productCartVo);
                }
            }
        }
        return voList;
    }

    @Override
    public boolean addCart(String productId, Integer totalNum,String categoryFlag) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        CmShopProduct product = cmShopProductService.queryProductInfoById(productId);
        if (oConvertUtils.isEmpty(product)){
            throw new RuntimeException("商品不存在");
        }
        // 验证商品能否加入
        this.checkProduct(product.getShopSku(), product, totalNum);
        CmShopUserCart cart = this.getOne(new LambdaQueryWrapper<CmShopUserCart>()
                .eq(CmShopUserCart::getUserId, user.getId())
                .eq(CmShopUserCart::getProductId, productId)
                .eq(CmShopUserCart::getSpecSkuId, product.getShopSku().getId())
                .eq(CmShopUserCart::getCartType,categoryFlag)
                .eq(CmShopUserCart::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (cart != null) {
            // 更新
            CmShopUserCart updateBean = new CmShopUserCart();
            updateBean.setId(cart.getId());
            updateBean.setTotalNum(cart.getTotalNum() + totalNum);
            return this.updateById(updateBean);
        } else {
            // 新增
            CmShopUserCart saveBean = new CmShopUserCart();
            saveBean.setJoinPrice(product.getShopSku().getProductPrice());
            saveBean.setUserId(user.getId());
            saveBean.setSpecSkuId(product.getShopSku().getId());
            saveBean.setTotalNum(totalNum);
            saveBean.setProductId(productId);
            saveBean.setShopSupplierId(product.getSupplierId());
            saveBean.setCartType(categoryFlag);
            return this.save(saveBean);
        }
    }

    @Override
    public Integer getTotalCartNum(String productId) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if(oConvertUtils.isEmpty(user)){
            return 0;
        }
        QueryWrapper<CmShopUserCart> wrapper = new QueryWrapper<>();
        wrapper.select("sum(total_num) as totalNum");
        wrapper.eq("user_id", user.getId());
        wrapper.eq("product_id", productId);
        CmShopUserCart cart = this.getOne(wrapper);
        if (oConvertUtils.isEmpty(cart)) {
            return 0;
        } else {
            return cart.getTotalNum();
        }
    }

    @Override
    public Boolean subCart(String productId) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        CmShopProduct product = cmShopProductService.queryProductInfoById(productId);
        if (oConvertUtils.isEmpty(product)){
            throw new RuntimeException("商品不存在");
        }
        CmShopUserCart cart = this.getOne(new LambdaQueryWrapper<CmShopUserCart>().eq(CmShopUserCart::getUserId, user.getId()).eq(CmShopUserCart::getProductId, productId)
                .eq(CmShopUserCart::getSpecSkuId, product.getShopSku().getId()).eq(CmShopUserCart::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (cart.getTotalNum() > 1) {
            // 更新
            CmShopUserCart updateBean = new CmShopUserCart();
            updateBean.setId(cart.getId());
            updateBean.setTotalNum(cart.getTotalNum() - 1);
            return this.updateById(updateBean);
        } else {
            // 删除
            return this.removeById(cart.getId());
        }
    }

    @Override
    public Boolean delCart(String... cartIds) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        return this.remove(new LambdaQueryWrapper<CmShopUserCart>().eq(CmShopUserCart::getUserId, user.getId()).in(CmShopUserCart::getId, cartIds));
    }

    @Override
    public void clearAll(String cartIds) {
        this.removeByIds(Arrays.asList(cartIds.split(",")));
    }

    @Override
    public Boolean clearCart(String cartType) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<CmShopUserCart> cartList = this.list(new LambdaQueryWrapper<CmShopUserCart>().eq(CmShopUserCart::getUserId, sysUser.getId()).eq(CmShopUserCart::getCartType,cartType));
        if (CollectionUtils.isEmpty(cartList)){
            return false;
        }
        return this.removeBatchByIds(cartList.stream().map(CmShopUserCart::getId).collect(Collectors.toList()));
    }

    @Override
    @Transactional
    public Integer addBatchCart(JSONArray jsonArray, String categoryFlag) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopUser user = cmShopUserService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(user)){
            throw new RuntimeException("用户不存在");
        }
        List<CmAddCartParam> cartList = JSON.parseArray(jsonArray.toJSONString(), CmAddCartParam.class);

        if (CollectionUtils.isEmpty(cartList)){
            throw new RuntimeException("添加商品为空");
        }

        //先删除不在购物车里数据
        List<String> productIdList = cartList.stream().map(CmAddCartParam::getProductId).collect(Collectors.toList());

        List<CmShopUserCart> allCart = this.list(new LambdaQueryWrapper<CmShopUserCart>()
                .eq(CmShopUserCart::getUserId, sysUser.getId())
                .eq(CmShopUserCart::getCartType, categoryFlag));

        List<String> idsToRemove = allCart.stream().filter(item -> !productIdList.contains(item.getProductId())).map(CmShopUserCart::getId).collect(Collectors.toList());
        this.removeBatchByIds(idsToRemove);

        Integer totalCartNum = 0;
        for (CmAddCartParam cartParam : cartList) {
            CmShopProduct product = cmShopProductService.queryProductInfoById(cartParam.getProductId());
            if (oConvertUtils.isEmpty(product)){
                throw new RuntimeException("商品不存在");
            }
            // 验证商品能否加入
            this.checkProduct(product.getShopSku(), product, cartParam.getTotalNum());
            CmShopUserCart cart = this.getOne(new LambdaQueryWrapper<CmShopUserCart>()
                    .eq(CmShopUserCart::getUserId, user.getId())
                    .eq(CmShopUserCart::getProductId, cartParam.getProductId())
                    .eq(CmShopUserCart::getSpecSkuId, product.getShopSku().getId())
                    .eq(CmShopUserCart::getCartType,categoryFlag)
                    .eq(CmShopUserCart::getDelFlag, CommonConstant.DEL_FLAG_0));
            //存在先修改则新增
            if (oConvertUtils.isNotEmpty(cart)) {
                cart.setTotalNum(cartParam.getTotalNum());
                this.updateById(cart);
            }else {
                this.addCmShopUserCart(product,categoryFlag,user.getId(),cartParam);
            }
            totalCartNum += cartParam.getTotalNum();
        }
        return totalCartNum;
    }

    private void addCmShopUserCart(CmShopProduct product, String categoryFlag, String userId, CmAddCartParam cartParam) {
        CmShopUserCart saveBean = new CmShopUserCart();
        saveBean.setJoinPrice(product.getShopSku().getProductPrice());
        saveBean.setSpecSkuId(product.getShopSku().getId());
        saveBean.setShopSupplierId(product.getSupplierId());
        saveBean.setCartType(categoryFlag);
        saveBean.setUserId(userId);
        saveBean.setTotalNum(cartParam.getTotalNum());
        saveBean.setProductId(cartParam.getProductId());
        this.save(saveBean);
    }

    /**
     * 设置商品的会员价
     * @param vo
     * @param user
     */
    public void setProductListGradeMoney(ProductCartVo vo, CmShopUser user) {
        vo.setIsUserGrade(false);
        if (Integer.valueOf(ShopConstant.IS_ENABLE_GRADE_N).equals(user.getGradeId())) {
            return;
        }
        ShopUserGrade grade = shopUserGradeService.getById(user.getGradeId());
        if (oConvertUtils.isEmpty(grade) || CommonConstant.DEL_FLAG_1.equals(grade.getDelFlag())) {
            return;
        }
        // 判断商品是否参与会员折扣
        if (ShopConstant.IS_ENABLE_GRADE_N.equals(vo.getIsEnableGrade())) {
            return;
        }
        BigDecimal discountRatio = null;
        int aloneGradeType = 10;
        // 商品单独设置了会员折扣
        JSONObject aloneGradeEquity = JSON.parseObject(vo.getAloneGradeEquity());
        if (ShopConstant.IS_ENABLE_GRADE_Y.equals(vo.getIsAloneGrade()) && oConvertUtils.isNotEmpty(aloneGradeEquity.getString("" + user.getGradeId()))) {
            if (vo.getAloneGradeType() == 10) {
                // 折扣比例
                discountRatio = BigDecimal.valueOf(aloneGradeEquity.getDoubleValue("" + user.getGradeId())).divide(new BigDecimal(100));
            } else {
                aloneGradeType = 20;
                discountRatio = BigDecimal.valueOf(aloneGradeEquity.getDoubleValue("" + user.getGradeId())).divide(vo.getProductPrice(),2, BigDecimal.ROUND_DOWN);
            }
        } else {
            // 折扣比例
            discountRatio = new BigDecimal(grade.getEquity()).divide(new BigDecimal(100));
        }
        if (discountRatio.compareTo(BigDecimal.ONE) < 0) {
            // 标记参与会员折扣
            vo.setIsUserGrade(true);
            // 会员折扣后的商品总金额
            if (aloneGradeType == 20) {
                vo.setProductPrice(aloneGradeEquity.getBigDecimal("" + user.getGradeId()));
            } else {
                vo.setProductPrice(vo.getProductPrice().multiply(discountRatio));
            }
        } else {
            vo.setIsUserGrade(false);
        }
    }

    /**
     * 验证商品是否可以购买
     * @param productSku
     * @param product
     * @param totalNum
     * @return
     */
    private void checkProduct(CmShopProductSku productSku, CmShopProduct product, Integer totalNum) {
        // 判断商品是否下架
        if (oConvertUtils.isEmpty(product) || CommonConstant.DEL_FLAG_1.equals(product.getDelFlag()) || !ShopConstant.PRODUCT_STATUS_XSZ.equals(product.getProductStatus())) {
            throw new RuntimeException("很抱歉，商品信息不存在或已下架");
        }
        // 判断商品库存
        if (totalNum > productSku.getStockNum()) {
            throw new RuntimeException("很抱歉，商品库存不足");
        }
    }

}
