package org.jeecg.modules.system.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.system.entity.CmCertificationInfo;

/**
 * @Description: cm_certification_info
 * @Author: jeecg-boot
 * @Date:   2025-09-12
 * @Version: V1.0
 */
public interface CmCertificationInfoMapper extends BaseMapper<CmCertificationInfo> {

    public int saveInfo(CmCertificationInfo cmCertificationInfo);

    IPage<CmCertificationInfo> certifiedEnterpriseList(@Param("page") Page<CmCertificationInfo> page, @Param("info")CmCertificationInfo certificationInfo);
}
