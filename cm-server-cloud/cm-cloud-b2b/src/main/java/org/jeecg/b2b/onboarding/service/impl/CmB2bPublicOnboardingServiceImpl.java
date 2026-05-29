package org.jeecg.b2b.onboarding.service.impl;

import org.apache.shiro.SecurityUtils;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.onboarding.service.ICmB2bPublicOnboardingService;
import org.jeecg.b2b.onboarding.vo.PublicClaimVO;
import org.jeecg.b2b.onboarding.vo.PublicOnboardingApplyVO;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
public class CmB2bPublicOnboardingServiceImpl implements ICmB2bPublicOnboardingService {

    private static final String MERCHANT_TYPE_SUPPLIER = ICmB2bMerchantUserService.MERCHANT_TYPE_SUPPLIER;
    private static final String MERCHANT_TYPE_STORE = ICmB2bMerchantUserService.MERCHANT_TYPE_STORE;
    private static final String APPLY_SOURCE_PUBLIC_FORM = "PUBLIC_FORM";
    private static final String B2B_SUPPLIER_ROLE_CODE = "b2b_supplier";
    private static final String B2B_STORE_ROLE_CODE = "b2b_store";
    private static final String CLAIM_CODE_KEY_PREFIX = "b2b:onboarding:claim:";

    @Autowired
    private ICmB2bSupplierService supplierService;

    @Autowired
    private ICmB2bStoreService storeService;

    @Autowired
    private ICmB2bMerchantUserService merchantUserService;

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> apply(PublicOnboardingApplyVO vo) {
        validateApply(vo);
        if (MERCHANT_TYPE_SUPPLIER.equals(vo.getMerchantType())) {
            return applySupplier(vo);
        }
        return applyStore(vo);
    }

    @Override
    public Map<String, Object> sendClaimCode(PublicClaimVO vo) {
        validateMerchantRef(vo.getMerchantType(), vo.getMerchantId());
        CmB2bMerchantUser owner = merchantUserService.getOwner(vo.getMerchantType(), vo.getMerchantId());
        if (owner == null || isBlank(owner.getPhone())) {
            throw new JeecgBootException("未找到可认领的主体手机号");
        }
        if (!isBlank(vo.getPhone()) && !owner.getPhone().equals(vo.getPhone())) {
            throw new JeecgBootException("手机号与入驻联系人手机号不一致");
        }
        validateClaimableSubject(vo.getMerchantType(), vo.getMerchantId());

        String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        storeClaimCode(vo.getMerchantType(), vo.getMerchantId(), owner.getPhone(), code);

        Map<String, Object> result = new HashMap<>();
        result.put("merchantType", vo.getMerchantType());
        result.put("merchantId", vo.getMerchantId());
        result.put("phone", maskPhone(owner.getPhone()));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claim(PublicClaimVO vo) {
        validateMerchantRef(vo.getMerchantType(), vo.getMerchantId());
        LoginUser loginUser = getCurrentLoginUser();
        CmB2bMerchantUser owner = merchantUserService.getOwner(vo.getMerchantType(), vo.getMerchantId());
        if (owner == null) {
            throw new JeecgBootException("未找到B2B主体负责人绑定关系");
        }
        if (owner.getBindStatus() != null && owner.getBindStatus() == 1) {
            throw new JeecgBootException("该主体已被认领");
        }
        if (!phoneMatches(loginUser, owner) && !claimCodeMatches(vo, owner)) {
            throw new JeecgBootException("当前用户手机号与入驻联系人手机号不一致，请先完成短信验证");
        }

        if (MERCHANT_TYPE_SUPPLIER.equals(vo.getMerchantType())) {
            return claimSupplier(vo.getMerchantId(), loginUser);
        }
        return claimStore(vo.getMerchantId(), loginUser);
    }

    protected LoginUser getCurrentLoginUser() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal instanceof LoginUser) {
            return (LoginUser) principal;
        }
        throw new JeecgBootException("请先登录后再认领B2B主体");
    }

    protected void saveSupplier(CmB2bSupplier supplier) {
        supplierService.save(supplier);
    }

    protected void saveStore(CmB2bStore store) {
        storeService.save(store);
    }

    private Map<String, Object> applySupplier(PublicOnboardingApplyVO vo) {
        CmB2bSupplier supplier = new CmB2bSupplier();
        supplier.setSupplierName(vo.getName());
        fillSupplier(supplier, vo);
        saveSupplier(supplier);
        merchantUserService.createPendingOwnerForPublic(MERCHANT_TYPE_SUPPLIER, supplier.getId(), vo.getContactPhone());
        return applyResult(MERCHANT_TYPE_SUPPLIER, supplier.getId());
    }

    private Map<String, Object> applyStore(PublicOnboardingApplyVO vo) {
        CmB2bStore store = new CmB2bStore();
        store.setStoreName(vo.getName());
        fillStore(store, vo);
        saveStore(store);
        merchantUserService.createPendingOwnerForPublic(MERCHANT_TYPE_STORE, store.getId(), vo.getContactPhone());
        return applyResult(MERCHANT_TYPE_STORE, store.getId());
    }

    private void fillSupplier(CmB2bSupplier supplier, PublicOnboardingApplyVO vo) {
        supplier.setAuthType(vo.getAuthType());
        supplier.setLogoId(vo.getLogoId());
        supplier.setStoreType(vo.getStoreType());
        supplier.setMainCategory(vo.getMainCategory());
        supplier.setContactPerson(vo.getContactPerson());
        supplier.setContactPhone(vo.getContactPhone());
        supplier.setAddress(vo.getAddress());
        supplier.setBusinessLicense(vo.getBusinessLicense());
        supplier.setBankAccount(vo.getBankAccount());
        supplier.setBankName(vo.getBankName());
        supplier.setBankNo(vo.getBankNo());
        supplier.setDescription(vo.getDescription());
        supplier.setStorePhotos(vo.getStorePhotos());
        supplier.setMapAddress(vo.getMapAddress());
        supplier.setCoordinate(vo.getCoordinate());
        supplier.setStatus(0);
        supplier.setReviewStatus(0);
        supplier.setOperationStatus(0);
        supplier.setApplySource(APPLY_SOURCE_PUBLIC_FORM);
        supplier.setCreateBy("public");
        supplier.setCreateTime(new Date());
        supplier.setDelFlag(0);
    }

    private void fillStore(CmB2bStore store, PublicOnboardingApplyVO vo) {
        store.setAuthType(vo.getAuthType());
        store.setLogoId(vo.getLogoId());
        store.setStoreType(vo.getStoreType());
        store.setMainCategory(vo.getMainCategory());
        store.setContactPerson(vo.getContactPerson());
        store.setContactPhone(vo.getContactPhone());
        store.setAddress(vo.getAddress());
        store.setBusinessLicense(vo.getBusinessLicense());
        store.setBankAccount(vo.getBankAccount());
        store.setBankName(vo.getBankName());
        store.setBankNo(vo.getBankNo());
        store.setDescription(vo.getDescription());
        store.setStorePhotos(vo.getStorePhotos());
        store.setMapAddress(vo.getMapAddress());
        store.setCoordinate(vo.getCoordinate());
        store.setStatus(0);
        store.setReviewStatus(0);
        store.setOperationStatus(0);
        store.setApplySource(APPLY_SOURCE_PUBLIC_FORM);
        store.setCreateBy("public");
        store.setCreateTime(new Date());
        store.setDelFlag(0);
    }

    private Map<String, Object> claimSupplier(String supplierId, LoginUser loginUser) {
        CmB2bSupplier supplier = supplierService.getById(supplierId);
        if (supplier == null) {
            throw new JeecgBootException("供应商不存在");
        }
        validateClaimableStatus(supplier.getReviewStatus(), supplier.getOperationStatus());
        merchantUserService.claimOwner(MERCHANT_TYPE_SUPPLIER, supplierId, loginUser);
        supplier.setOperationStatus(1);
        supplier.setStatus(1);
        supplier.setUpdateBy(loginUser.getUsername());
        supplier.setUpdateTime(new Date());
        supplierService.updateById(supplier);
        sysBaseAPI.addUserRole(loginUser.getId(), B2B_SUPPLIER_ROLE_CODE);
        return claimResult(MERCHANT_TYPE_SUPPLIER, supplierId, B2B_SUPPLIER_ROLE_CODE);
    }

    private Map<String, Object> claimStore(String storeId, LoginUser loginUser) {
        CmB2bStore store = storeService.getById(storeId);
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        validateClaimableStatus(store.getReviewStatus(), store.getOperationStatus());
        merchantUserService.claimOwner(MERCHANT_TYPE_STORE, storeId, loginUser);
        store.setOperationStatus(1);
        store.setStatus(1);
        store.setUpdateBy(loginUser.getUsername());
        store.setUpdateTime(new Date());
        storeService.updateById(store);
        sysBaseAPI.addUserRole(loginUser.getId(), B2B_STORE_ROLE_CODE);
        return claimResult(MERCHANT_TYPE_STORE, storeId, B2B_STORE_ROLE_CODE);
    }

    private void validateApply(PublicOnboardingApplyVO vo) {
        if (vo == null) {
            throw new JeecgBootException("入驻申请不能为空");
        }
        if (!MERCHANT_TYPE_SUPPLIER.equals(vo.getMerchantType()) && !MERCHANT_TYPE_STORE.equals(vo.getMerchantType())) {
            throw new JeecgBootException("入驻类型只允许 SUPPLIER 或 STORE");
        }
        if (isBlank(vo.getAuthType()) || isBlank(vo.getName()) || isBlank(vo.getContactPerson())
                || isBlank(vo.getContactPhone()) || isBlank(vo.getAddress()) || isBlank(vo.getMainCategory())) {
            throw new JeecgBootException("入驻类型、认证类型、名称、主营类别、联系人、联系电话和联系地址不能为空");
        }
        validateStoreType(vo.getStoreType());
        if (("MERCHANT".equals(vo.getAuthType()) || "SUPPLIER".equals(vo.getAuthType()))
                && isBlank(vo.getBusinessLicense())) {
            throw new JeecgBootException("商户或供应商认证时营业执照不能为空");
        }
    }

    private void validateStoreType(Integer storeType) {
        if (storeType != null && storeType != 1 && storeType != 2 && storeType != 3) {
            throw new JeecgBootException("店铺类别只允许 1=普通、2=自营、3=文旅优选");
        }
    }

    private void validateMerchantRef(String merchantType, String merchantId) {
        if (!MERCHANT_TYPE_SUPPLIER.equals(merchantType) && !MERCHANT_TYPE_STORE.equals(merchantType)) {
            throw new JeecgBootException("主体类型只允许 SUPPLIER 或 STORE");
        }
        if (isBlank(merchantId)) {
            throw new JeecgBootException("主体ID不能为空");
        }
    }

    private void validateClaimableSubject(String merchantType, String merchantId) {
        if (MERCHANT_TYPE_SUPPLIER.equals(merchantType)) {
            CmB2bSupplier supplier = supplierService.getById(merchantId);
            if (supplier == null) {
                throw new JeecgBootException("供应商不存在");
            }
            validateClaimableStatus(supplier.getReviewStatus(), supplier.getOperationStatus());
            return;
        }
        CmB2bStore store = storeService.getById(merchantId);
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        validateClaimableStatus(store.getReviewStatus(), store.getOperationStatus());
    }

    private void validateClaimableStatus(Integer reviewStatus, Integer operationStatus) {
        if (reviewStatus == null || reviewStatus != 1) {
            throw new JeecgBootException("主体审核通过后才允许认领");
        }
        if (operationStatus != null && operationStatus != 0) {
            throw new JeecgBootException("主体当前状态不允许认领");
        }
    }

    private boolean phoneMatches(LoginUser loginUser, CmB2bMerchantUser owner) {
        return loginUser != null && !isBlank(loginUser.getPhone()) && loginUser.getPhone().equals(owner.getPhone());
    }

    private boolean claimCodeMatches(PublicClaimVO vo, CmB2bMerchantUser owner) {
        if (isBlank(vo.getSmsCode()) || redisTemplate == null) {
            return false;
        }
        Object cachedCode = redisTemplate.opsForValue().get(claimCodeKey(vo.getMerchantType(), vo.getMerchantId(), owner.getPhone()));
        return vo.getSmsCode().equals(cachedCode);
    }

    private void storeClaimCode(String merchantType, String merchantId, String phone, String code) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(claimCodeKey(merchantType, merchantId, phone), code, 10, TimeUnit.MINUTES);
        }
    }

    private String claimCodeKey(String merchantType, String merchantId, String phone) {
        return CLAIM_CODE_KEY_PREFIX + merchantType + ":" + merchantId + ":" + phone;
    }

    private Map<String, Object> applyResult(String merchantType, String merchantId) {
        Map<String, Object> result = new HashMap<>();
        result.put("merchantType", merchantType);
        result.put("merchantId", merchantId);
        result.put("reviewStatus", 0);
        return result;
    }

    private Map<String, Object> claimResult(String merchantType, String merchantId, String roleCode) {
        Map<String, Object> result = new HashMap<>();
        result.put("merchantType", merchantType);
        result.put("merchantId", merchantId);
        result.put("operationStatus", 1);
        result.put("roleCode", roleCode);
        return result;
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
