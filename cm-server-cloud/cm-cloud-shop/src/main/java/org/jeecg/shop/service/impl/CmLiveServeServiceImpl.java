package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.util.IPageUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmLiveServe;
import org.jeecg.shop.enums.ServeItemEnum;
import org.jeecg.shop.mapper.CmLiveServeMapper;
import org.jeecg.shop.params.CmSupplierParam;
import org.jeecg.shop.service.ICmLiveServeService;
import org.jeecg.common.util.GeoDistanceUtils;
import org.jeecg.shop.vo.CmServeItemHot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;
import java.util.List;

/**
 * @Description: 服务信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
@Service
public class CmLiveServeServiceImpl extends ServiceImpl<CmLiveServeMapper, CmLiveServe> implements ICmLiveServeService {

    @Autowired
    private CmLiveServeMapper liveServeMapper;

    @Override
    public CmLiveServe getServiceInfoById(String serviceId) {
        return liveServeMapper.getServiceInfoById(serviceId);
    }

    @Override
    public IPage<CmServeItemHot> queryHotServeItemList(CmSupplierParam param) {
        param.setPageNo((param.getPageNo() - 1) * param.getPageSize());
        List<CmServeItemHot> serveItemList = liveServeMapper.queryHotServeItemList(param);
        Integer serveItemCount = liveServeMapper.queryHotServeItemCount(param);
        if (!CollectionUtils.isEmpty(serveItemList)){
            for (CmServeItemHot serveItemHot : serveItemList) {
                if (oConvertUtils.isEmpty(serveItemHot.getSupplierName()) && oConvertUtils.isEmpty(serveItemHot.getCoordinate())){
                    CmServeItemHot it =liveServeMapper.querySupplierInfo(serveItemHot.getId());
                    if (oConvertUtils.isNotEmpty(it)){
                        serveItemHot.setSupplierName(it.getSupplierName());
                        serveItemHot.setCoordinate(it.getCoordinate());
                    }
                }
                if (oConvertUtils.isNotEmpty(param.getLongitude()) && oConvertUtils.isNotEmpty(param.getLatitude())){
                    if (oConvertUtils.isNotEmpty(serveItemHot.getCoordinate())){
                        String[] coordinate = serveItemHot.getCoordinate().split(",");
                        double distance = GeoDistanceUtils.distanceBetweenGcjAndBd(param.getLatitude(),param.getLongitude(), Double.valueOf(coordinate[1]), Double.valueOf(coordinate[0]));
                        serveItemHot.setDistance(Math.round(distance * 10) / 10.0);
                    }
                }
                serveItemHot.setServiceLabel_dictText(ServeItemEnum.getName(serveItemHot.getServiceLabel()));
            }
        }
        JSONObject jo = new JSONObject();
        jo.put(CommonConstant.PAGE_NO, param.getPageNo());
        jo.put(CommonConstant.PAGE_SIZE, param.getPageSize());
        jo.put(CommonConstant.COUNT, serveItemCount);
        jo.put(CommonConstant.COLLECT, serveItemList);
        return IPageUtil.conversionPageFromJson(jo, CmServeItemHot.class);
    }
}
