package org.jeecg.shop.service;

import org.jeecg.shop.entity.CmShopSupplierAccount;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_shop_supplier_account
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
public interface ICmShopSupplierAccountService extends IService<CmShopSupplierAccount> {

    Boolean editSupplierAccount(CmShopSupplierAccount cmShopSupplierAccount);
}
