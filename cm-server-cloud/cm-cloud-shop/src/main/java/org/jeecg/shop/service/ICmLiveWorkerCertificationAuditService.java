package org.jeecg.shop.service;

import org.jeecg.shop.entity.CmLiveWorkerCertificationAudit;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_live_worker_certification_audit
 * @Author: jeecg-boot
 * @Date:   2024-09-06
 * @Version: V1.0
 */
public interface ICmLiveWorkerCertificationAuditService extends IService<CmLiveWorkerCertificationAudit> {

    void examine(CmLiveWorkerCertificationAudit cmLiveWorkerCertificationAudit);
}
