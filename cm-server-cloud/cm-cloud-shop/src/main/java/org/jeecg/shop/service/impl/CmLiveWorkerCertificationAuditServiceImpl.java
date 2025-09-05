package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.CommonAPI;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.constant.FillRuleConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmLiveServeProvider;
import org.jeecg.shop.entity.CmLiveStoreClerk;
import org.jeecg.shop.entity.CmLiveWorkerCertificationAudit;
import org.jeecg.shop.mapper.CmLiveWorkerCertificationAuditMapper;
import org.jeecg.shop.service.ICmLiveServeProviderService;
import org.jeecg.shop.service.ICmLiveStoreClerkService;
import org.jeecg.shop.service.ICmLiveWorkerCertificationAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @Description: cm_live_worker_certification_audit
 * @Author: jeecg-boot
 * @Date: 2024-09-06
 * @Version: V1.0
 */
@Service
public class CmLiveWorkerCertificationAuditServiceImpl extends ServiceImpl<CmLiveWorkerCertificationAuditMapper, CmLiveWorkerCertificationAudit> implements ICmLiveWorkerCertificationAuditService {

    @Autowired
    private CmLiveWorkerCertificationAuditMapper cmLiveWorkerCertificationAuditMapper;
    @Autowired
    private ICmLiveStoreClerkService cmLiveStoreClerkService;
    @Autowired
    private ICmLiveServeProviderService cmLiveServeProviderService;
    @Resource
    private ISysBaseAPI sysBaseApi;
    @Lazy
    @Resource
    private CommonAPI commonApi;

    @Override
    public void examine(CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit) {
        //审批同意
        String SPZT_TG = "1";
        //审批驳回
        String SPZT_BH = "2";
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        // 1、首先判断状态
        String sftg = cmLiveWorkerCertificationAudit.getSftg();
        // 2、如果是审批通过 则新增到其他俩个表
        if (SPZT_TG.equals(sftg)) {
            // 2、新增到cm_live_serve_provider表中
            CmLiveServeProvider provider = new CmLiveServeProvider();
            // 生成编码
            Result result = sysBaseApi.executeByRuleCode(FillRuleConstant.JOB_NUM, new JSONObject());
            provider.setCode(result.getResult().toString());
            provider.setName(cmLiveWorkerCertificationAudit.getName());
            provider.setDelFlag(CommonConstant.DEL_FLAG_0);
            provider.setPhone(cmLiveWorkerCertificationAudit.getPhoneNumber());
            provider.setSupplierId(cmLiveWorkerCertificationAudit.getSupplierId());
            LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            //增加服务人员账号
            String userId = commonApi.createDefaultRoleUser("fwry", result.getResult().toString(), provider.getName(), StringUtils.isNotEmpty(sysUser.getOrgCode()) ? sysUser.getOrgCode() : "0");
            provider.setUserId(userId);
            cmLiveServeProviderService.save(provider);
            cmLiveWorkerCertificationAudit.setAuditorId(user.getId());
            cmLiveWorkerCertificationAudit.setAuditorName(user.getRealname());
            cmLiveWorkerCertificationAudit.setAuditTime(new Date());
            cmLiveWorkerCertificationAudit.setAuditStatus(1);
            cmLiveWorkerCertificationAudit.setCertificationStatus(2);
            cmLiveWorkerCertificationAudit.setServeProviderId(provider.getId());
            //添加人员到门店里
            if (oConvertUtils.isNotEmpty(cmLiveWorkerCertificationAudit.getStoreId())){
                CmLiveStoreClerk cmLiveStoreClerk = new CmLiveStoreClerk();
                cmLiveStoreClerk.setMobile(provider.getPhone());
                cmLiveStoreClerk.setRealName(provider.getName());
                cmLiveStoreClerk.setStatus("1");
                cmLiveStoreClerk.setStoreId(cmLiveWorkerCertificationAudit.getStoreId());
                cmLiveStoreClerk.setUserId(provider.getId());
                cmLiveStoreClerk.setShopSupplierId(provider.getSupplierId());
                cmLiveStoreClerkService.save(cmLiveStoreClerk);
            }
        }else if(SPZT_BH.equals(sftg)) {
            cmLiveWorkerCertificationAudit.setAuditorId(user.getId());
            cmLiveWorkerCertificationAudit.setAuditorName(user.getRealname());
            cmLiveWorkerCertificationAudit.setAuditTime(new Date());
            cmLiveWorkerCertificationAudit.setAuditStatus(1);
            cmLiveWorkerCertificationAudit.setCertificationStatus(3);
        }
        cmLiveWorkerCertificationAuditMapper.updateById(cmLiveWorkerCertificationAudit);
    }
}
