package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopTourismProduct;
import org.jeecg.shop.vo.SupplierBuyVo;
import org.jeecg.shop.vo.TourismParam;

import java.util.List;

/**
 * @Description: 旅游产品表
 * @Author: jeecg-boot
 * @Date:   2024-11-04
 * @Version: V1.0
 */
public interface ICmShopTourismProductService extends IService<CmShopTourismProduct> {

    Boolean addTourismProduct(JSONObject jsonObject);

    Boolean editTourismProduct(JSONObject jsonObject);

    IPage<CmShopTourismProduct> queryPageList(CmShopTourismProduct cmShopTourismProduct, Integer pageNo, Integer pageSize);

    List<SupplierBuyVo> queryOrderProductListByNow(TourismParam tourismParam);

    CmShopTourismProduct queryTourismInfoByIdForApp(String id);

    /**
     * 旅游产品下拉列表
     */
    List<CmShopTourismProduct> optionList(CmShopTourismProduct cmShopTourismProduct);
}
