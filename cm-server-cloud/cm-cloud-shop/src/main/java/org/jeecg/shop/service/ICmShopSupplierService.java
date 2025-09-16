package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.shop.entity.CmShopSupplier;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.params.CmShopSupplierParam;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.vo.CmSupplierVo;

import java.math.BigDecimal;

/**
 * @Description: 商户基本信息
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
public interface ICmShopSupplierService extends IService<CmShopSupplier> {

    Boolean add(JSONObject jsonObject);

    Boolean backFreezeMoney(String supplierId, BigDecimal money);

    Boolean totalMoney(String supplierId, BigDecimal money);

    Boolean freezeMoney(String supplierId, BigDecimal money);

    Boolean addShopSupplierApp(CmShopSupplierParam supplierParam);

    IPage<CmSupplierVo> querySupplierListByType(CmSupplierParam supplierParam);

    CmSupplierVo querySupplierById(String supplierId,String supplierType,Double latitude,Double longitude);

    Boolean addSupplier(JSONObject jsonObject);
}
