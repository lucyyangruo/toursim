package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.entity.CmShopProductComment;
import org.jeecg.shop.entity.CmShopUser;
import org.jeecg.shop.mapper.CmShopProductCommentMapper;
import org.jeecg.shop.service.ICmShopProductCommentService;
import org.jeecg.shop.service.ICmShopProductService;
import org.jeecg.shop.service.ICmShopUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;


/**
 * @Description: cm_shop_product_comment
 * @Author: jeecg-boot
 * @Date:   2024-08-29
 * @Version: V1.0
 */
@Service
public class CmShopProductCommentServiceImpl extends ServiceImpl<CmShopProductCommentMapper, CmShopProductComment> implements ICmShopProductCommentService {

    @Autowired
    private ICmShopProductService productService;
    @Autowired
    private ICmShopUserService shopUserService;

    @Override
    public IPage<CmShopProductComment> queryPageList(Page<CmShopProductComment> page, QueryWrapper<CmShopProductComment> queryWrapper) {
        Page<CmShopProductComment> productCommentPage = page(page, queryWrapper);
        List<CmShopProductComment> productCommentList = productCommentPage.getRecords();
        if (!CollectionUtils.isEmpty(productCommentList)){
            for (CmShopProductComment pc : productCommentList) {
                List<CmShopProduct> productList = productService.queryProductListByIds(Arrays.asList(pc.getProductId().split(",")));
                CmShopUser shopUser = shopUserService.getById(pc.getUserId());
                if (!CollectionUtils.isEmpty(productList)){
                    pc.setShopProductList(productList);
                }
                if (oConvertUtils.isNotEmpty(shopUser)){
                    pc.setNickName(shopUser.getNickname());
                }
            }
        }
        return productCommentPage;
    }
}
