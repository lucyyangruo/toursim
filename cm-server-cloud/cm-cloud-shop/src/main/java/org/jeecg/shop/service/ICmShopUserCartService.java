package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.shop.entity.CmShopUserCart;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.vo.ProductCartVo;

import java.util.List;

/**
 * @Description: 用户购物车
 * @Author: jeecg-boot
 * @Date:   2025-02-28
 * @Version: V1.0
 */
public interface ICmShopUserCartService extends IService<CmShopUserCart> {

    List<ProductCartVo> queryMyCartList(String categoryFlag);

    boolean addCart(String productId, Integer totalNum,String categoryFlag);

    Integer getTotalCartNum(String productId);

    Boolean subCart(String productId);

    Boolean delCart(String... cartIds);

    void clearAll(String cartIds);

    Boolean clearCart(String cartType);

    Integer addBatchCart(JSONArray jsonArray, String categoryFlag);
}
