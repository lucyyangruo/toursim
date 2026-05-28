package org.jeecg.b2b.store.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.mapper.CmB2bStoreMapper;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.store.vo.StoreApplyVO;
import org.jeecg.b2b.store.vo.StoreReviewVO;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class CmB2bStoreServiceImpl extends ServiceImpl<CmB2bStoreMapper, CmB2bStore>
        implements ICmB2bStoreService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    private static final AtomicInteger accountSeq = new AtomicInteger(1);
    private static final String B2B_STORE_ROLE_ID = "b2b_role_store";

    /** 门店申请入驻：保存主记录，状态初始化为待审核（0）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> apply(StoreApplyVO vo) {
        CmB2bStore store = new CmB2bStore();
        store.setStoreName(vo.getStoreName());
        store.setStoreType(vo.getStoreType() != null ? vo.getStoreType() : 1);
        store.setContactPerson(vo.getContactPerson());
        store.setContactPhone(vo.getContactPhone());
        store.setContactEmail(vo.getContactEmail());
        store.setProvince(vo.getProvince());
        store.setCity(vo.getCity());
        store.setAddress(vo.getAddress());
        store.setBusinessLicense(vo.getBusinessLicense());
        store.setStatus(0);
        store.setCreateTime(new Date());
        save(store);

        Map<String, Object> result = new HashMap<>();
        result.put("id", store.getId());
        result.put("status", 0);
        result.put("statusLabel", "待审核");
        return result;
    }

    /**
     * 审核门店入驻申请。
     * 通过（status=1）时自动生成登录账号（store_+yyyyMMdd+4位序号），V1 初始密码固定为 Cm@123456。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(StoreReviewVO vo) {
        CmB2bStore store = getById(vo.getId());
        if (store == null) {
            throw new JeecgBootException("门店不存在");
        }
        if (store.getStatus() != 0) {
            throw new JeecgBootException("只能审核状态为【待审核】的门店");
        }
        if (vo.getStatus() != 1 && vo.getStatus() != 2) {
            throw new JeecgBootException("审核结果只允许 1=通过 或 2=拒绝");
        }

        store.setStatus(vo.getStatus());
        store.setReviewRemark(vo.getReviewRemark());
        store.setReviewer(vo.getReviewer());
        store.setReviewTime(new Date());

        String loginAccount = null;
        String initialPassword = null;

        if (vo.getStatus() == 1) {
            String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
            String seq = String.format("%04d", accountSeq.getAndIncrement());
            loginAccount = "store_" + datePart + seq;
            initialPassword = "Cm@123456";
            store.setLoginAccount(loginAccount);
            log.info("门店审核通过，分配账号：{}", loginAccount);
        }

        updateById(store);

        // 审核通过后在 sys_user 中创建真实可登录账号
        if (vo.getStatus() == 1 && loginAccount != null) {
            try {
                JSONObject userJson = new JSONObject();
                userJson.put("username", loginAccount);
                userJson.put("password", initialPassword);
                userJson.put("realname", store.getStoreName());
                userJson.put("status", 1);
                userJson.put("usertype", "2");        // 普通用户
                userJson.put("selectedroles", B2B_STORE_ROLE_ID);
                userJson.put("selecteddeparts", "");
                sysBaseAPI.addUser(userJson);
                log.info("门店 sys_user 账号创建成功：{}", loginAccount);
            } catch (Exception e) {
                log.error("调用 system 服务创建门店账号失败，账号={}，原因：{}", loginAccount, e.getMessage());
                throw new JeecgBootException("审核通过但创建登录账号失败，请联系管理员：" + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", store.getId());
        result.put("status", vo.getStatus());
        if (loginAccount != null) {
            result.put("loginAccount", loginAccount);
            result.put("initialPassword", initialPassword);
        }
        return result;
    }

    /** 变更门店状态，仅允许设置为 1（启用）或 3（停用），不经过审核流程。 */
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
        store.setReviewRemark(remark);
        store.setUpdateTime(new Date());
        updateById(store);
    }
}
