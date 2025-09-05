package org.jeecg.shop.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopSupplierCapital;

import java.util.List;
import java.util.Map;

public interface CmShopSupplierCapitalMapper extends BaseMapper<CmShopSupplierCapital> {

    List<Map<String, String>> querySupplierFlowType(@Param("param") JSONObject jsonObject);
}
