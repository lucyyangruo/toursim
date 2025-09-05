package org.jeecg.shop.service;

import org.jeecg.shop.entity.CmShopSupplierCash;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * @Description: cm_shop_supplier_cash
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
public interface ICmShopSupplierCashService extends IService<CmShopSupplierCash> {

    boolean confirmPayment(String id);

    Boolean apply(Map<String, Object> paramMap);
}
