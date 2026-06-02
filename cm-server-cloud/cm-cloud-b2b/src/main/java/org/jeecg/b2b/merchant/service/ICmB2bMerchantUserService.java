package org.jeecg.b2b.merchant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.common.system.vo.LoginUser;

public interface ICmB2bMerchantUserService extends IService<CmB2bMerchantUser> {

    String MERCHANT_TYPE_SUPPLIER = "SUPPLIER";
    String MERCHANT_TYPE_STORE = "STORE";
    String MEMBER_ROLE_OWNER = "OWNER";

    void validateNoActiveOwnerApplication(String merchantType, String userId);

    void createPendingOwner(String merchantType, String merchantId, LoginUser loginUser, String phone);

    void createPendingOwnerForPublic(String merchantType, String merchantId, String phone);

    CmB2bMerchantUser getOwner(String merchantType, String merchantId);

    CmB2bMerchantUser activateOwner(String merchantType, String merchantId);

    CmB2bMerchantUser claimOwner(String merchantType, String merchantId, LoginUser loginUser);

    void revokeByMerchant(String merchantType, String merchantId);

    boolean isBoundOwner(String merchantType, String merchantId, String userId);

    String getActiveOwnerMerchantId(String merchantType, String userId);

    CmB2bMerchantUser getApplicationStatus(String merchantType, String userId, String phone);
}
