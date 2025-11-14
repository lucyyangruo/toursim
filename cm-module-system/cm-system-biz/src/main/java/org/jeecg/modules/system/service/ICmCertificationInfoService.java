package org.jeecg.modules.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.system.entity.CmCertificationInfo;
import org.jeecg.modules.system.vo.OpenAccountNotifyVo;

/**
 * @Description: cm_certification_info
 * @Author: jeecg-boot
 * @Date:   2025-09-12
 * @Version: V1.0
 */
public interface ICmCertificationInfoService extends IService<CmCertificationInfo> {

    void approve(CmCertificationInfo cmCertificationInfo);

    void saveInfo(CmCertificationInfo cmCertificationInfo);

    /**
     * 已认证企业列表
     */
    Result<IPage<CmCertificationInfo>> certifiedEnterpriseList(CmCertificationInfo certificationInfo, Integer pageNo, Integer pageSize);
}
