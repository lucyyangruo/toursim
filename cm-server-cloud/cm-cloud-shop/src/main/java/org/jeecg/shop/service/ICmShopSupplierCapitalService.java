package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopSupplierCapital;

import java.util.List;
import java.util.Map;

/**
 * 供应商资金明细表
 */
public interface ICmShopSupplierCapitalService extends IService<CmShopSupplierCapital> {

    IPage<CmShopSupplierCapital> getPageList(JSONObject jsonObject);

    List<Map<String, String>> querySupplierFlowType(JSONObject jsonObject);
}
