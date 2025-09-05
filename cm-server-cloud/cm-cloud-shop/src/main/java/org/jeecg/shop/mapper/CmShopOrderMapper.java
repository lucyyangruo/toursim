package org.jeecg.shop.mapper;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.params.CmMyOrderAppParam;
import org.jeecg.shop.vo.CmMyOrderAppVo;

import java.util.List;
import java.util.Map;

/**
 * @Description: 订单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-09
 * @Version: V1.0
 */
public interface CmShopOrderMapper extends BaseMapper<CmShopOrder> {

    Map<String, String> queryOrderStatusType(@Param("permissionSql") String permissionSql,@Param("orderIdList")List<String> orderIdList);

    Map<String, String> queryOrderStatusTypeNew(@Param("permissionSql") String permissionSql,@Param("orderFlag") String orderFlag);

    List<String> queryOrderIdbyCategoryIdList(@Param("categoryIdList") List<String> categoryIdList);

    List<CmMyOrderAppVo> queryMyOrderList(@Param("param") CmMyOrderAppParam param);

    Integer queryMyOrderCount(@Param("param") CmMyOrderAppParam param);

    String queryShopOrderFlag(@Param("orderId") String orderId);

    JSONObject querySupplierOrderStatusType(@Param("supplierId") String supplierId);
}
