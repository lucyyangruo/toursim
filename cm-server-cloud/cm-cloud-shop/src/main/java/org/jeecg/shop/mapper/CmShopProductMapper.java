package org.jeecg.shop.mapper;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopProduct;

/**
 * @Description: 商品记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-26
 * @Version: V1.0
 */
public interface CmShopProductMapper extends BaseMapper<CmShopProduct> {

    Map<String,String> getProductStatusNum(@Param("categoryIdList") List<String> categoryIdList,@Param("permissionSql")String permissionSql);

    CmShopProduct queryProductInfoById(@Param("productId") String productId);

    List<CmShopProduct> queryProductListByIds(@Param("productIdList") List<String> productIdList);

    List<CmShopProduct> querySupplierProductListApp(@Param("param") JSONObject param);

    Integer querySupplierProductCountApp(@Param("param") JSONObject param);
}
