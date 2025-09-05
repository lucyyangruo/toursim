package org.jeecg.shop.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopSupplierCapital;
import org.jeecg.shop.mapper.CmShopSupplierCapitalMapper;
import org.jeecg.shop.service.ICmShopSupplierCapitalService;
import org.jeecg.shop.vo.SupplierCapitalParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CmShopSupplierCapitalServiceImpl extends ServiceImpl<CmShopSupplierCapitalMapper, CmShopSupplierCapital> implements ICmShopSupplierCapitalService {

    @Override
    public IPage<CmShopSupplierCapital> getPageList(JSONObject jsonObject) {
        SupplierCapitalParam supplierCapital = JSONObject.parseObject(jsonObject.toJSONString(), SupplierCapitalParam.class);
        Page<CmShopSupplierCapital> page = new Page<>(supplierCapital.getPageNo(), supplierCapital.getPageSize());
        LambdaQueryWrapper<CmShopSupplierCapital> wrapper = new LambdaQueryWrapper<>();
        if (oConvertUtils.isNotEmpty(supplierCapital.getStartDay())) {
            wrapper.ge(CmShopSupplierCapital::getCreateTime, supplierCapital.getStartDay()+" 00:00:00");
        }
        if (oConvertUtils.isNotEmpty(supplierCapital.getEndDay())) {
            wrapper.lt(CmShopSupplierCapital::getCreateTime, supplierCapital.getEndDay()+" 23:59:59");
        }
        if (oConvertUtils.isNotEmpty(supplierCapital.getFlowType())) {
            wrapper.eq(CmShopSupplierCapital::getFlowType, supplierCapital.getFlowType());
        }
        wrapper.eq(CmShopSupplierCapital::getSupplierId, supplierCapital.getSupplierId());
        wrapper.orderByDesc(CmShopSupplierCapital::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public List<Map<String, String>> querySupplierFlowType(JSONObject jsonObject) {
        return baseMapper.querySupplierFlowType(jsonObject);
    }
}
