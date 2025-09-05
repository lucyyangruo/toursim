package org.jeecg.shop.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmLiveOrders;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 订单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
public interface CmLiveOrdersMapper extends BaseMapper<CmLiveOrders> {

    IPage<CmLiveOrders> getPageList(Page page, @Param("shopSupplierId") String shopSupplierId);
}
