package org.jeecg.shop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmLiveServe;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.vo.CmServeItemHot;

/**
 * @Description: 服务信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
public interface CmLiveServeMapper extends BaseMapper<CmLiveServe> {

    /**
     * 关联查询服务信息
     * @param serviceId
     * @return
     */
    CmLiveServe getServiceInfoById(String serviceId);

    List<CmServeItemHot> queryHotServeItemList(@Param("param") CmSupplierParam param);
    Integer queryHotServeItemCount(@Param("param") CmSupplierParam param);

    CmServeItemHot querySupplierInfo(@Param("serveId") String serveId);
}
