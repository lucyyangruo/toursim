package org.jeecg.b2b.supplier.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierMapper;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;
import org.jeecg.b2b.supplier.vo.SupplierApplyVO;
import org.jeecg.b2b.supplier.vo.SupplierReviewVO;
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
public class CmB2bSupplierServiceImpl extends ServiceImpl<CmB2bSupplierMapper, CmB2bSupplier>
        implements ICmB2bSupplierService {

    @Autowired
    private ISysBaseAPI sysBaseAPI;

    private static final AtomicInteger accountSeq = new AtomicInteger(1);
    private static final String B2B_SUPPLIER_ROLE_ID = "b2b_role_supplier";

    /** 供应商申请入驻：保存主记录，状态初始化为待审核（0）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> apply(SupplierApplyVO vo) {
        CmB2bSupplier supplier = new CmB2bSupplier();
        supplier.setSupplierName(vo.getSupplierName());
        supplier.setContactPerson(vo.getContactPerson());
        supplier.setContactPhone(vo.getContactPhone());
        supplier.setContactEmail(vo.getContactEmail());
        supplier.setProvince(vo.getProvince());
        supplier.setCity(vo.getCity());
        supplier.setAddress(vo.getAddress());
        supplier.setBusinessLicense(vo.getBusinessLicense());
        supplier.setCategoryIds(vo.getCategoryIds());
        supplier.setSupplySourceId(vo.getSupplySourceId());
        supplier.setStatus(0);
        supplier.setCreateTime(new Date());
        save(supplier);

        Map<String, Object> result = new HashMap<>();
        result.put("id", supplier.getId());
        result.put("status", 0);
        result.put("statusLabel", "待审核");
        return result;
    }

    /**
     * 审核供应商申请。
     * 通过（status=1）时自动生成登录账号（supplier_+yyyyMMdd+4位序号），V1 初始密码固定为 Cm@123456。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> review(SupplierReviewVO vo) {
        CmB2bSupplier supplier = getById(vo.getId());
        if (supplier == null) {
            throw new JeecgBootException("供应商不存在");
        }
        if (supplier.getStatus() != 0) {
            throw new JeecgBootException("只能审核状态为【待审核】的供应商");
        }

        supplier.setStatus(vo.getStatus());
        supplier.setReviewRemark(vo.getReviewRemark());
        supplier.setReviewTime(new Date());

        String loginAccount = null;
        String initialPassword = null;

        if (vo.getStatus() == 1) {
            String datePart = new SimpleDateFormat("yyyyMMdd").format(new Date());
            String seq = String.format("%04d", accountSeq.getAndIncrement());
            loginAccount = "supplier_" + datePart + seq;
            initialPassword = "Cm@123456";
            supplier.setLoginAccount(loginAccount);
            log.info("供应商审核通过，分配账号：{}", loginAccount);
        }

        updateById(supplier);

        // 审核通过后在 sys_user 中创建真实可登录账号
        if (vo.getStatus() == 1 && loginAccount != null) {
            try {
                JSONObject userJson = new JSONObject();
                userJson.put("username", loginAccount);
                userJson.put("password", initialPassword);
                userJson.put("realname", supplier.getSupplierName());
                userJson.put("status", 1);
                userJson.put("usertype", "2");        // 普通用户
                userJson.put("selectedroles", B2B_SUPPLIER_ROLE_ID);
                userJson.put("selecteddeparts", "");
                sysBaseAPI.addUser(userJson);
                log.info("供应商 sys_user 账号创建成功：{}", loginAccount);
            } catch (Exception e) {
                // system 服务不可达时不阻断主流程，但记录错误便于排查
                log.error("调用 system 服务创建供应商账号失败，账号={}，原因：{}", loginAccount, e.getMessage());
                throw new JeecgBootException("审核通过但创建登录账号失败，请联系管理员：" + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", supplier.getId());
        result.put("status", vo.getStatus());
        if (loginAccount != null) {
            result.put("loginAccount", loginAccount);
            result.put("initialPassword", initialPassword);
        }
        return result;
    }

    /** 变更供应商状态，仅允许设置为 1（启用）或 3（停用），不经过审核流程。 */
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
        supplier.setReviewRemark(remark);
        supplier.setReviewTime(new Date());
        updateById(supplier);
    }
}
