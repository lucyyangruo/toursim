package org.jeecg.shop.mapper;

import java.util.List;
import java.util.Map;

import io.lettuce.core.dynamic.annotation.Param;
import org.jeecg.shop.entity.CmShopOrderRefund;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 售后单记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-25
 * @Version: V1.0
 */
public interface CmShopOrderRefundMapper extends BaseMapper<CmShopOrderRefund> {

    Map<String, String> queryOrderRefundStatusType(@Param("permissionSql") String permissionSql,@Param("orderIdList")List<String> orderIdList);

    Integer querySupplierRefundOrderStatusType(@Param("supplierId")String supplierId);
}
