package org.jeecg.shop.service;

import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.vo.OrderBuyParam;
import org.jeecg.shop.vo.ProductBuyVo;
import org.jeecg.shop.vo.SupplierBuyVo;

import java.util.List;

/**
 * @Description: 商品记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
public interface ICmShopProductService extends IService<CmShopProduct> {

    void addCmShopProduct(CmShopProduct cmShopProduct);

    void updateByIdShopProduct(CmShopProduct cmShopProduct);

    List<CmShopProduct> querySelectList();
    IPage<CmShopProduct> queryPageList(Integer pageNo,Integer pageSize,CmShopProduct cmShopProduct);

    IPage<CmShopProduct> querySupplierProductListApp(Integer pageNo,Integer pageSize,CmShopProduct cmShopProduct);

    JSONArray getProductTypeList(String categoryFlag);

    CmShopProduct queryProductInfoById(String productId);

    List<CmShopProduct> queryProductListByIds(List<String> productIdList);

    List<SupplierBuyVo> queryOrderProductListByNow(OrderBuyParam masterOrderBuyParam);

    CmShopProduct queryShopOrRestaurantInfoByIdForApp(String id);

    List<CmShopProduct> queryProductListBySupplierId(String supplierId,Integer limit);
}
