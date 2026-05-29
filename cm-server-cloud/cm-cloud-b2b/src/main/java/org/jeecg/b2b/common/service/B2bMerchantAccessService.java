package org.jeecg.b2b.common.service;

import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class B2bMerchantAccessService {

    @Autowired
    private ICmB2bMerchantUserService merchantUserService;

    public LoginUser currentUser() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal instanceof LoginUser) {
            return (LoginUser) principal;
        }
        throw new JeecgBootException("请先登录");
    }

    public boolean isAdmin(LoginUser user) {
        String roleCode = user == null ? null : user.getRoleCode();
        return StringUtils.contains(roleCode, "admin") || StringUtils.contains(roleCode, "b2b_admin");
    }

    public String resolveSupplierId(String requestedSupplierId) {
        LoginUser user = currentUser();
        if (isAdmin(user)) {
            return requestedSupplierId;
        }
        String supplierId = merchantUserService.getActiveOwnerMerchantId(
                ICmB2bMerchantUserService.MERCHANT_TYPE_SUPPLIER, user.getId());
        if (StringUtils.isBlank(supplierId)) {
            throw new JeecgBootException("当前用户未绑定已启用的B2B供应商主体");
        }
        if (StringUtils.isNotBlank(requestedSupplierId) && !supplierId.equals(requestedSupplierId)) {
            throw new JeecgBootException("无权访问该供应商数据");
        }
        return supplierId;
    }

    public String resolveStoreId(String requestedStoreId) {
        LoginUser user = currentUser();
        if (isAdmin(user)) {
            return requestedStoreId;
        }
        String storeId = merchantUserService.getActiveOwnerMerchantId(
                ICmB2bMerchantUserService.MERCHANT_TYPE_STORE, user.getId());
        if (StringUtils.isBlank(storeId)) {
            throw new JeecgBootException("当前用户未绑定已启用的B2B门店主体");
        }
        if (StringUtils.isNotBlank(requestedStoreId) && !storeId.equals(requestedStoreId)) {
            throw new JeecgBootException("无权访问该门店数据");
        }
        return storeId;
    }
}
