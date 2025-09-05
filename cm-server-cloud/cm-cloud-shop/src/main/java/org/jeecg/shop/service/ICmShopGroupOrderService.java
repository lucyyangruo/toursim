package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.shop.entity.CmShopGroupOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.params.CmShopGroupOrderParam;
import org.jeecg.shop.vo.CmShopGroupOrderVo;

/**
 * @Description: cm_shop_group_order
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
public interface ICmShopGroupOrderService extends IService<CmShopGroupOrder> {

    IPage<CmShopGroupOrderVo> queryPageList(Page<CmShopGroupOrder> page, CmShopGroupOrderParam cmShopGroupOrder);

    /**
     * 订单详情
     */
    CmShopGroupOrderVo getDetail(CmShopGroupOrder cmShopGroupOrder);
}
