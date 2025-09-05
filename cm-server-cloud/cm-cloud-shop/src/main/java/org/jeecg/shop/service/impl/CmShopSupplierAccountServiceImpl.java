package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopSupplier;
import org.jeecg.shop.entity.CmShopSupplierAccount;
import org.jeecg.shop.mapper.CmShopSupplierAccountMapper;
import org.jeecg.shop.service.ICmShopSupplierAccountService;
import org.jeecg.shop.service.ICmShopSupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: cm_shop_supplier_account
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
@Service
public class CmShopSupplierAccountServiceImpl extends ServiceImpl<CmShopSupplierAccountMapper, CmShopSupplierAccount> implements ICmShopSupplierAccountService {

    @Autowired
    private ICmShopSupplierService supplierService;

    @Override
    public Boolean editSupplierAccount(CmShopSupplierAccount cmShopSupplierAccount) {
        CmShopSupplier supplier = supplierService.getById(cmShopSupplierAccount.getSupplierId());
        if (oConvertUtils.isEmpty(supplier)){
            throw new RuntimeException("供应商不存在");
        }
        return SqlHelper.retBool(baseMapper.updateById(cmShopSupplierAccount));
    }
}
