package org.jeecg.b2b.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.mapper.CmB2bMerchantUserMapper;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class CmB2bMerchantUserServiceImpl
        extends ServiceImpl<CmB2bMerchantUserMapper, CmB2bMerchantUser>
        implements ICmB2bMerchantUserService {

    @Override
    public void validateNoActiveOwnerApplication(String merchantType, String userId) {
        long count = count(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("user_id", userId)
                .eq("member_role", MEMBER_ROLE_OWNER)
                .in("bind_status", 0, 1)
                .eq("del_flag", 0));
        if (count > 0) {
            throw new JeecgBootException("当前用户已存在同类型B2B身份申请或绑定");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPendingOwner(String merchantType, String merchantId, LoginUser loginUser, String phone) {
        long count = count(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("merchant_id", merchantId)
                .eq("user_id", loginUser.getId())
                .eq("member_role", MEMBER_ROLE_OWNER)
                .eq("del_flag", 0));
        if (count > 0) {
            return;
        }
        CmB2bMerchantUser merchantUser = new CmB2bMerchantUser();
        merchantUser.setMerchantType(merchantType);
        merchantUser.setMerchantId(merchantId);
        merchantUser.setUserId(loginUser.getId());
        merchantUser.setUsername(loginUser.getUsername());
        merchantUser.setPhone(phone);
        merchantUser.setMemberRole(MEMBER_ROLE_OWNER);
        merchantUser.setBindStatus(0);
        merchantUser.setCreateBy(loginUser.getUsername());
        merchantUser.setCreateTime(new Date());
        merchantUser.setDelFlag(0);
        save(merchantUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createPendingOwnerForPublic(String merchantType, String merchantId, String phone) {
        long count = count(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("merchant_id", merchantId)
                .eq("member_role", MEMBER_ROLE_OWNER)
                .eq("del_flag", 0));
        if (count > 0) {
            return;
        }
        CmB2bMerchantUser merchantUser = new CmB2bMerchantUser();
        merchantUser.setMerchantType(merchantType);
        merchantUser.setMerchantId(merchantId);
        merchantUser.setPhone(phone);
        merchantUser.setMemberRole(MEMBER_ROLE_OWNER);
        merchantUser.setBindStatus(0);
        merchantUser.setCreateBy("public");
        merchantUser.setCreateTime(new Date());
        merchantUser.setDelFlag(0);
        save(merchantUser);
    }

    @Override
    public CmB2bMerchantUser getOwner(String merchantType, String merchantId) {
        return getOne(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("merchant_id", merchantId)
                .eq("member_role", MEMBER_ROLE_OWNER)
                .eq("del_flag", 0)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmB2bMerchantUser activateOwner(String merchantType, String merchantId) {
        CmB2bMerchantUser owner = getOwner(merchantType, merchantId);
        if (owner == null) {
            throw new JeecgBootException("未找到B2B主体负责人绑定关系");
        }
        if (owner.getUserId() == null || owner.getUserId().trim().isEmpty()) {
            throw new JeecgBootException("公开入驻主体尚未认领，不能直接激活绑定");
        }
        owner.setBindStatus(1);
        owner.setBindTime(new Date());
        owner.setUpdateTime(new Date());
        updateById(owner);
        return owner;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CmB2bMerchantUser claimOwner(String merchantType, String merchantId, LoginUser loginUser) {
        CmB2bMerchantUser owner = getOwner(merchantType, merchantId);
        if (owner == null) {
            throw new JeecgBootException("未找到B2B主体负责人绑定关系");
        }
        owner.setUserId(loginUser.getId());
        owner.setUsername(loginUser.getUsername());
        owner.setBindStatus(1);
        owner.setBindTime(new Date());
        owner.setUpdateBy(loginUser.getUsername());
        owner.setUpdateTime(new Date());
        updateById(owner);
        return owner;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeByMerchant(String merchantType, String merchantId) {
        CmB2bMerchantUser owner = getOwner(merchantType, merchantId);
        if (owner != null) {
            owner.setBindStatus(2);
            owner.setUpdateTime(new Date());
            updateById(owner);
        }
    }

    @Override
    public boolean isBoundOwner(String merchantType, String merchantId, String userId) {
        return count(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("merchant_id", merchantId)
                .eq("user_id", userId)
                .eq("member_role", MEMBER_ROLE_OWNER)
                .eq("bind_status", 1)
                .eq("del_flag", 0)) > 0;
    }

    @Override
    public CmB2bMerchantUser getApplicationStatus(String merchantType, String userId, String phone) {
        CmB2bMerchantUser byUser = getOne(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("user_id", userId)
                .eq("del_flag", 0)
                .orderByDesc("create_time")
                .last("LIMIT 1"));
        if (byUser != null) {
            return byUser;
        }
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        return getOne(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("phone", phone)
                .eq("del_flag", 0)
                .orderByDesc("create_time")
                .last("LIMIT 1"));
    }

    @Override
    public String getActiveOwnerMerchantId(String merchantType, String userId) {
        CmB2bMerchantUser owner = getOne(new QueryWrapper<CmB2bMerchantUser>()
                .eq("merchant_type", merchantType)
                .eq("user_id", userId)
                .eq("member_role", MEMBER_ROLE_OWNER)
                .eq("bind_status", 1)
                .eq("del_flag", 0)
                .last("LIMIT 1"));
        return owner == null ? null : owner.getMerchantId();
    }
}
