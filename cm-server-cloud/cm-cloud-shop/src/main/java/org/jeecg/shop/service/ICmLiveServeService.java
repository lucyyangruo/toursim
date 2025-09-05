package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.shop.entity.CmLiveServe;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.vo.CmServeItemHot;

/**
 * @Description: 服务信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
public interface ICmLiveServeService extends IService<CmLiveServe> {

    /**
     * 关联查询服务信息
     * @param serviceId
     * @return
     */
    CmLiveServe getServiceInfoById(String serviceId);

    IPage<CmServeItemHot> queryHotServeItemList(CmSupplierParam supplierParam);
}
