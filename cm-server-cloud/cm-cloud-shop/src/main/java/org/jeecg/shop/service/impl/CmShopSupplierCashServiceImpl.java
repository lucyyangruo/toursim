package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.constant.ShopConstant;
import org.jeecg.shop.entity.CmShopSupplier;
import org.jeecg.shop.entity.CmShopSupplierAccount;
import org.jeecg.shop.entity.CmShopSupplierCash;
import org.jeecg.shop.mapper.CmShopSupplierCashMapper;
import org.jeecg.shop.service.ICmShopSupplierAccountService;
import org.jeecg.shop.service.ICmShopSupplierCashService;
import org.jeecg.shop.service.ICmShopSupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * @Description: cm_shop_supplier_cash
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Service
public class CmShopSupplierCashServiceImpl extends ServiceImpl<CmShopSupplierCashMapper, CmShopSupplierCash> implements ICmShopSupplierCashService {

    @Autowired
    private CmShopSupplierCashMapper cmShopSupplierCashMapper;
    @Autowired
    private ICmShopSupplierService cmShopSupplierService;
    @Autowired
    private ICmShopSupplierAccountService supplierAccountService;

    /**
     * 确认已打款
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmPayment(String id) {
        CmShopSupplierCash cash = this.getById(id);
        cash.setUpdateTime(new Date());
        cash.setApplyStatus(40);// 已付款
        // 1、更新状态
        cmShopSupplierCashMapper.updateById(cash);
        // 2、处理业务逻辑
        cmShopSupplierService.totalMoney(cash.getSupplierId(), cash.getMoney());
        return true;
    }

    @Override
    public Boolean apply(Map<String, Object> paramMap) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BigDecimal money = new BigDecimal(paramMap.get("money").toString());
        Integer payType = Integer.valueOf(paramMap.get("payType").toString());
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(supplier)){
            throw new RuntimeException("当前登录账号不是供应商，提现失败");
        }
        CmShopSupplierAccount supplierAccount = supplierAccountService.getOne(new LambdaQueryWrapper<CmShopSupplierAccount>()
                .eq(CmShopSupplierAccount::getSupplierId, supplier.getId())
                .eq(CmShopSupplierAccount::getDelFlag, CommonConstant.DEL_FLAG_0));
        if (oConvertUtils.isEmpty(supplierAccount)){
            throw new RuntimeException("请填写提现账户信息");
        }
        validation(supplier,paramMap,supplierAccount);
        CmShopSupplierCash supplierCash = new CmShopSupplierCash();
        supplierCash.setSupplierId(supplier.getId());
        supplierCash.setApplyStatus(ShopConstant.APPLY_STATUS_DSH);
        supplierCash.setMoney(money);
        supplierCash.setPayType(payType);
        supplierCash.setDelFlag(CommonConstant.DEL_FLAG_0);
        save(supplierCash);
        return cmShopSupplierService.freezeMoney(supplier.getId(), supplierCash.getMoney());
    }

    /**
     * 数据验证
     * @param supplier
     * @param paramMap
     * @param account
     * @return
     */
    private Boolean validation(CmShopSupplier supplier, Map<String, Object> paramMap, CmShopSupplierAccount account) {
        BigDecimal money = new BigDecimal(paramMap.get("money").toString());
        Integer payType = Integer.valueOf(paramMap.get("payType").toString());
        //最低提现佣金
        if (money.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("提现金额不正确");
        }
        if (supplier.getMoney().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("没有可提现金额");
        }
        if (money.compareTo(supplier.getMoney()) > 0) {
            throw new RuntimeException("提现金额不能大于可提现金额");
        }
        if(ShopConstant.PAY_TYPE_ZFB.equals(payType)) {
            if(oConvertUtils.isEmpty(account.getAlipayName()) || oConvertUtils.isEmpty(account.getAlipayAccount())){
                throw new RuntimeException("请补全支付宝提现信息");
            }
        }else if (ShopConstant.PAY_TYPE_YHK.equals(payType)) {
            if (oConvertUtils.isEmpty(account.getBankName()) || oConvertUtils.isEmpty(account.getBankAccount()) || oConvertUtils.isEmpty(account.getBankCard())) {
                throw new RuntimeException("请补全银行卡提现信息");
            }
        }else {
            throw new RuntimeException("提现方式不正确");
        }
        return true;
    }
}
