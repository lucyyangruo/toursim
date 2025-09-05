package org.jeecg.shop.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.shop.entity.CmShopGroupOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.shop.params.CmShopGroupOrderParam;
import org.jeecg.shop.vo.CmShopGroupOrderVo;
import org.jeecg.shop.vo.CmShopMyOrderVo;

/**
 * @Description: cm_shop_group_order
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
public interface CmShopGroupOrderMapper extends BaseMapper<CmShopGroupOrder> {

    IPage<CmShopGroupOrderVo> queryPageList(@Param("page") Page<CmShopGroupOrder> page, @Param("param") CmShopGroupOrderParam cmShopGroupOrder);

    List<CmShopMyOrderVo> myOrder(@Param("userId") String userId);

    CmShopGroupOrderVo getDetail(String id);
}
