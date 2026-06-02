package org.jeecg.b2b.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.mapper.CmB2bStoreMapper;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.store.vo.StoreApplyVO;
import org.jeecg.b2b.store.vo.StoreReviewVO;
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
public class CmB2bStoreServiceImpl extends ServiceImpl<CmB2bStoreMapper, CmB2bStore>
        implements ICmB2bStoreService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    @Autowired
    private ICmB2bMerchantUserService merchantUserService;

    private static final String MERCHANT_TYPE = ICmB2bMerchantUserService.MERCHANT_TYPE_STORE;
    private static final String B2B_STORE_ROLE_CODE = "b2b_store";

    /** 门店申请入驻：登录用户提交主体资料，并创建负责人待审核绑定。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> apply(StoreApplyVO vo) {
        LoginUser loginUser = getCurrentLoginUser();
        merchantUserService.validateNoActiveOwnerApplication(MERCHANT_TYPE, loginUser.getId());
        validateStoreType(vo.getStoreType());

        CmB2bStore store = new CmB2bStore();
        store.setStoreName(vo.getStoreName());
        store.setAuthType(vo.getAuthType());
        store.setLogoId(vo.getLogoId());
        store.setStoreType(vo.getStoreType());
        store.setMainCategory(vo.getMainCategory());
        store.setContactPerson(vo.getContactPerson());
        store.setContactPhone(vo.getContactPhone());
        store.setContactEmail(vo.getContactEmail());
        store.setProvince(vo.getProvince());
        store.setCity(vo.getCity());
        store.setAddress(vo.getAddress());
        store.setBusinessLicense(vo.getBusinessLicense());
        store.setCategoryIds(vo.getCategoryIds());
        store.setBankAccount(vo.getBankAccount());
        store.setBankName(vo.getBankName());
        store.setBankNo(vo.getBankNo());
        store.setDescription(vo.getDescription());
        store.setStorePhotos(vo.getStorePhotos());
        store.setMapAddress(vo.getMapAddress());
        store.setCoordinate(vo.getCoordinate());
        store.setSupplySourceId(vo.getSupplySourceId());
        store.setStatus(0);
        store.setReviewStatus(0);
        store.setOperationStatus(0);
        store.setCreateBy(loginUser.getUsername());
        store.setCreateTime(new Date());
        save(store);
        merchantUserService.createPendingOwner(MERCHANT_TYPE, store.getId(), loginUser, vo.getContactPhone());

        Map<String, Object> result = new HashMap<>();
        result.put("id", store.getId());
        result.put("status", 0);
        result.put("reviewStatus", 0);
        result.put("operationStatus", 0);
        result.put("statusLabel", "待审核");
        return result;
    }

    /**
     * 审核门店入驻申请。
     * 通过时激活主体和负责人绑定，并给原登录用户增加 B2B 门店角色。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(StoreReviewVO vo) {
        CmB2bStore store = getById(vo.getId());
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        Integer reviewStatus = store.getReviewStatus() != null ? store.getReviewStatus() : store.getStatus();
        if (reviewStatus == null || reviewStatus != 0) {
            throw new JeecgBootException("只能审核状态为【待审核】的门店");
        }
        if (vo.getStatus() == null || (vo.getStatus() != 1 && vo.getStatus() != 2)) {
            throw new JeecgBootException("审核结果只允许 1=通过 或 2=拒绝");
        }
        if (vo.getStatus() == 2 && (vo.getReviewRemark() == null || vo.getReviewRemark().trim().isEmpty())) {
            throw new JeecgBootException("拒绝时必须填写审核备注");
        }

        store.setStatus(vo.getStatus());
        store.setReviewStatus(vo.getStatus());
        store.setOperationStatus(0);
        store.setReviewRemark(vo.getReviewRemark());
        store.setReviewer(vo.getReviewer());
        store.setReviewTime(new Date());

        String userId = null;
        String roleCode = null;
        boolean needClaim = false;
        if (vo.getStatus() == 1) {
            CmB2bMerchantUser owner = merchantUserService.getOwner(MERCHANT_TYPE, store.getId());
            if (owner == null) {
                throw new JeecgBootException("未找到B2B主体负责人绑定关系");
            }
            if (owner.getUserId() == null || owner.getUserId().trim().isEmpty()) {
                needClaim = true;
                store.setOperationStatus(0);
            } else {
                store.setOperationStatus(1);
                owner = merchantUserService.activateOwner(MERCHANT_TYPE, store.getId());
                userId = owner.getUserId();
                roleCode = B2B_STORE_ROLE_CODE;
                try {
                    sysBaseAPI.addUserRole(userId, roleCode);
                    log.info("门店审核通过，已给用户 {} 增加角色 {}", userId, roleCode);
                } catch (Exception e) {
                    log.error("调用 system 服务绑定门店角色失败，userId={}，原因：{}", userId, e.getMessage());
                    throw new JeecgBootException("审核通过但绑定B2B门店角色失败，请联系管理员：" + e.getMessage());
                }
            }
        } else {
            merchantUserService.revokeByMerchant(MERCHANT_TYPE, store.getId());
        }

        updateById(store);

        Map<String, Object> result = new HashMap<>();
        result.put("id", store.getId());
        result.put("status", vo.getStatus());
        result.put("reviewStatus", vo.getStatus());
        result.put("operationStatus", store.getOperationStatus());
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

    /** 变更门店业务状态，仅允许启用或停用，不经过审核流程。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(String id, Integer status, String remark) {
        if (status != 1 && status != 3) {
            throw new JeecgBootException("changeStatus 只允许设置为 1（启用）或 3（停用）");
        }
        CmB2bStore store = getById(id);
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        store.setStatus(status);
        store.setOperationStatus(status == 1 ? 1 : 2);
        store.setReviewRemark(remark);
        store.setUpdateTime(new Date());
        updateById(store);
    }

    protected LoginUser getCurrentLoginUser() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal instanceof LoginUser) {
            return (LoginUser) principal;
        }
        throw new JeecgBootException("请先登录后再提交B2B门店入驻申请");
    }
}
