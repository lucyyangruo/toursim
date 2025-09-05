package org.jeecg.shop.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopGroupOrder;
import org.jeecg.shop.enums.GroupOrderEnum;
import org.jeecg.shop.enums.ProductEnum;
import org.jeecg.shop.mapper.CmShopGroupMemberMapper;
import org.jeecg.shop.mapper.CmShopGroupOrderMapper;
import org.jeecg.shop.params.CmShopGroupOrderParam;
import org.jeecg.shop.service.ICmShopGroupOrderService;
import org.jeecg.shop.vo.CmShopGroupMemberVo;
import org.jeecg.shop.vo.CmShopGroupOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description: cm_shop_group_order
 * @Author: jeecg-boot
 * @Date:   2025-04-24
 * @Version: V1.0
 */
@Service
public class CmShopGroupOrderServiceImpl extends ServiceImpl<CmShopGroupOrderMapper, CmShopGroupOrder> implements ICmShopGroupOrderService {

    @Resource
    private CmShopGroupMemberMapper groupMemberMapper;
    @Autowired
    private ISysBaseAPI sysBaseAPI;

    /**
     * 列表查询
     */
    @Override
    public IPage<CmShopGroupOrderVo> queryPageList(Page<CmShopGroupOrder> page, CmShopGroupOrderParam cmShopGroupOrder) {
        IPage<CmShopGroupOrderVo> p = this.baseMapper.queryPageList(page, cmShopGroupOrder);
        List<CmShopGroupOrderVo> records = p.getRecords();
        for (CmShopGroupOrderVo record : records) {
            String productType = record.getProductType();
            if (ProductEnum.TOURISM_PRODUCT.getType().equals(productType)) {
                record.setProductName(record.getTourismmProductName());
            }
        }
        return p;
    }

    /**
     * 订单详情
     */
    @Override
    public CmShopGroupOrderVo getDetail(CmShopGroupOrder cmShopGroupOrder) {
        String id = cmShopGroupOrder.getId();
        CmShopGroupOrder order = getById(id);

        CmShopGroupOrderVo detail = this.baseMapper.getDetail(id);
        if (ProductEnum.TOURISM_PRODUCT.getType().equals(detail.getProductType())) {
            detail.setProductName(detail.getTourismmProductName());
        }
        // 发起人
        LoginUser user = sysBaseAPI.getUserById(detail.getPromoter());
        detail.setPromoterName(user.getRealname());
        // 状态
        String groupBuyOrderStatus = sysBaseAPI.queryDictItemsByCode("group_buy_order_status")
                .stream().filter(p -> detail.getOrderStatus().equals(p.getValue()))
                .map(DictModel::getText)
                .findFirst()
                .orElse("--");
        detail.setOrderStatusText(groupBuyOrderStatus);

        // 参团成员信息
        String orderStatus = order.getOrderStatus();
        if (GroupOrderEnum.INITIATING.getCode().equals(orderStatus) ) {
            detail.setMemberList(null);
//        } else if (GroupOrderEnum.INPROGRESS.getCode().equals(orderStatus)) {
        } else {
            // 查询参团成员信息
            List<CmShopGroupMemberVo> list = groupMemberMapper.getmemberByOrderId(id);
            detail.setMemberList(list);
        }
        return detail;
    }
}
