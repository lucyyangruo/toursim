package org.jeecg.b2b.supplier.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierMapper;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;
import org.jeecg.b2b.supplier.vo.SupplierApplyVO;
import org.jeecg.b2b.supplier.vo.SupplierReviewVO;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class CmB2bSupplierServiceImpl extends ServiceImpl<CmB2bSupplierMapper, CmB2bSupplier>
        implements ICmB2bSupplierService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private ICmB2bMerchantUserService merchantUserService;

    private static final String MERCHANT_TYPE = ICmB2bMerchantUserService.MERCHANT_TYPE_SUPPLIER;
    private static final String B2B_SUPPLIER_ROLE_CODE = "b2b_supplier";

    /** 供应商申请入驻：登录用户提交主体资料，并创建负责人待审核绑定。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> apply(SupplierApplyVO vo) {
        LoginUser loginUser = getCurrentLoginUser();
        merchantUserService.validateNoActiveOwnerApplication(MERCHANT_TYPE, loginUser.getId());
        validateStoreType(vo.getStoreType());

        CmB2bSupplier supplier = new CmB2bSupplier();
        supplier.setSupplierName(vo.getSupplierName());
        supplier.setAuthType(vo.getAuthType());
        supplier.setLogoId(vo.getLogoId());
        supplier.setStoreType(vo.getStoreType());
        supplier.setMainCategory(vo.getMainCategory());
        supplier.setContactPerson(vo.getContactPerson());
        supplier.setContactPhone(vo.getContactPhone());
        supplier.setContactEmail(vo.getContactEmail());
        supplier.setProvince(vo.getProvince());
        supplier.setCity(vo.getCity());
        supplier.setAddress(vo.getAddress());
        supplier.setBusinessLicense(vo.getBusinessLicense());
        supplier.setCategoryIds(vo.getCategoryIds());
        supplier.setBankAccount(vo.getBankAccount());
        supplier.setBankName(vo.getBankName());
        supplier.setBankNo(vo.getBankNo());
        supplier.setDescription(vo.getDescription());
        supplier.setStorePhotos(vo.getStorePhotos());
        supplier.setMapAddress(vo.getMapAddress());
        supplier.setCoordinate(vo.getCoordinate());
        supplier.setSupplySourceId(vo.getSupplySourceId());
        supplier.setCreditLimit(vo.getCreditLimit());
        supplier.setStatus(0);
        supplier.setReviewStatus(0);
        supplier.setOperationStatus(0);
        supplier.setCreateBy(loginUser.getUsername());
        supplier.setCreateTime(new Date());
        save(supplier);
        merchantUserService.createPendingOwner(MERCHANT_TYPE, supplier.getId(), loginUser, vo.getContactPhone());

        Map<String, Object> result = new HashMap<>();
        result.put("id", supplier.getId());
        result.put("status", 0);
        result.put("reviewStatus", 0);
        result.put("operationStatus", 0);
        result.put("statusLabel", "待审核");
        return result;
    }

    /**
     * 审核供应商申请。
     * 通过时激活主体和负责人绑定，并给原登录用户增加 B2B 供应商角色。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(SupplierReviewVO vo) {
        CmB2bSupplier supplier = getById(vo.getId());
        if (supplier == null) {
            throw new JeecgBootException("供应商不存在");
        }
        Integer reviewStatus = supplier.getReviewStatus() != null ? supplier.getReviewStatus() : supplier.getStatus();
        if (reviewStatus == null || reviewStatus != 0) {
            throw new JeecgBootException("只能审核状态为【待审核】的供应商");
        }
        if (vo.getStatus() == null || (vo.getStatus() != 1 && vo.getStatus() != 2)) {
            throw new JeecgBootException("审核结果只允许 1=通过 或 2=拒绝");
        }
        if (vo.getStatus() == 2 && (vo.getReviewRemark() == null || vo.getReviewRemark().trim().isEmpty())) {
            throw new JeecgBootException("拒绝时必须填写审核备注");
        }

        supplier.setStatus(vo.getStatus());
        supplier.setReviewStatus(vo.getStatus());
        supplier.setOperationStatus(0);
        supplier.setReviewRemark(vo.getReviewRemark());
        supplier.setReviewTime(new Date());

        String userId = null;
        String roleCode = null;
        boolean needClaim = false;
        if (vo.getStatus() == 1) {
            CmB2bMerchantUser owner = merchantUserService.getOwner(MERCHANT_TYPE, supplier.getId());
            if (owner == null) {
                throw new JeecgBootException("未找到B2B主体负责人绑定关系");
            }
            if (owner.getUserId() == null || owner.getUserId().trim().isEmpty()) {
                needClaim = true;
                supplier.setOperationStatus(0);
            } else {
                supplier.setOperationStatus(1);
                owner = merchantUserService.activateOwner(MERCHANT_TYPE, supplier.getId());
                userId = owner.getUserId();
                roleCode = B2B_SUPPLIER_ROLE_CODE;
                try {
                    sysBaseAPI.addUserRole(userId, roleCode);
                    log.info("供应商审核通过，已给用户 {} 增加角色 {}", userId, roleCode);
                } catch (Exception e) {
                    log.error("调用 system 服务绑定供应商角色失败，userId={}，原因：{}", userId, e.getMessage());
                    throw new JeecgBootException("审核通过但绑定B2B供应商角色失败，请联系管理员：" + e.getMessage());
                }
            }
        } else {
            merchantUserService.revokeByMerchant(MERCHANT_TYPE, supplier.getId());
        }

        updateById(supplier);

        Map<String, Object> result = new HashMap<>();
        result.put("id", supplier.getId());
        result.put("status", vo.getStatus());
        result.put("reviewStatus", vo.getStatus());
        result.put("operationStatus", supplier.getOperationStatus());
        result.put("needClaim", needClaim);
        if (userId != null) {
            result.put("userId", userId);
            result.put("roleCode", roleCode);
        }
        return result;
    }

    private void validateStoreType(Integer storeType) {
        if (storeType != null && storeType != 1 && storeType != 2 && storeType != 3) {
            throw new JeecgBootException("店铺类别只允许 1=普通、2=自营、3=文旅优选");
        }
    }

    /** 变更供应商业务状态，仅允许启用或停用，不经过审核流程。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(String id, Integer status, String remark) {
        if (status != 1 && status != 3) {
            throw new JeecgBootException("changeStatus 只允许设置为 1（通过）或 3（停用）");
        }
        CmB2bSupplier supplier = getById(id);
        if (supplier == null) {
            throw new JeecgBootException("供应商不存在");
        }
        supplier.setStatus(status);
        supplier.setOperationStatus(status == 1 ? 1 : 2);
        supplier.setReviewRemark(remark);
        supplier.setReviewTime(new Date());
        updateById(supplier);
    }

    protected LoginUser getCurrentLoginUser() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal instanceof LoginUser) {
            return (LoginUser) principal;
        }
        throw new JeecgBootException("请先登录后再提交B2B供应商入驻申请");
    }
}
