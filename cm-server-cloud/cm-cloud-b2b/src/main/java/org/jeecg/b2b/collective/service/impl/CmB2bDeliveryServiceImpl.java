package org.jeecg.b2b.collective.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrder;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrderItem;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderItemMapper;
import org.jeecg.b2b.collective.mapper.CmB2bCollectiveOrderMapper;
import org.jeecg.b2b.collective.mapper.CmB2bDeliveryMapper;
import org.jeecg.b2b.collective.service.ICmB2bDeliveryService;
import org.jeecg.b2b.collective.vo.ShipVO;
import org.jeecg.b2b.stock.service.ICmB2bStockService;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class CmB2bDeliveryServiceImpl extends ServiceImpl<CmB2bDeliveryMapper, CmB2bDelivery>
        implements ICmB2bDeliveryService {

    @Autowired
    private CmB2bCollectiveOrderItemMapper collectiveItemMapper;
    @Autowired
    private ICmB2bStockService stockService;
    @Autowired
    private CmB2bCollectiveOrderMapper collectiveOrderMapper;

    /**
     * 录入发货：更新发货记录为已发货（1）→ 扣减供应商库存 → 累加集采明细 deliveredQty。
     * 全部明细发货完成时关闭集采单（status=3），否则置为发货中（2）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ship(ShipVO vo) {
        // 1. Validate delivery record
        CmB2bDelivery delivery = getById(vo.getDeliveryId());
        if (delivery == null) {
            throw new JeecgBootException("发货单不存在");
        }
        if (delivery.getStatus() != 0) {
            throw new JeecgBootException("只能发货【待发货】状态的单");
        }

        Date now = new Date();

        // 2. Update delivery record
        delivery.setStatus(1);
        delivery.setLogisticsCompany(vo.getLogisticsCompany());
        delivery.setTrackingNo(vo.getTrackingNo());
        delivery.setShippedTime(now);
        delivery.setUpdateTime(now);
        if (vo.getRemark() != null) {
            delivery.setReceiveRemark(vo.getRemark());
        }
        updateById(delivery);

        // 3. Deduct stock and get collective item info
        CmB2bCollectiveOrderItem item = collectiveItemMapper.selectById(delivery.getCollectiveItemId());
        if (item != null) {
            try {
                stockService.deductStock(item.getSupplierId(), item.getProductId(),
                        delivery.getDeliveryQty(), delivery.getId());
            } catch (Exception e) {
                log.warn("ship: 扣减库存失败，deliveryId={}，msg={}", delivery.getId(), e.getMessage());
            }

            // 4. Update collective item deliveredQty
            item.setDeliveredQty(item.getDeliveredQty() + delivery.getDeliveryQty());
            item.setUpdateTime(now);
            collectiveItemMapper.updateById(item);
        }

        // 5. Check if all items in this collective order are fully delivered
        List<CmB2bCollectiveOrderItem> allItems = collectiveItemMapper.selectByCollectiveOrderId(delivery.getCollectiveOrderId());
        boolean allDelivered = allItems.stream()
                .allMatch(i -> i.getDeliveredQty() != null && i.getTotalQty() != null
                        && i.getDeliveredQty() >= i.getTotalQty());

        CmB2bCollectiveOrder co = collectiveOrderMapper.selectById(delivery.getCollectiveOrderId());
        if (co != null) {
            co.setOrderStatus(allDelivered ? 3 : 2);
            co.setUpdateTime(now);
            collectiveOrderMapper.updateById(co);
        }
    }

    /** 按集采单查询全部发货记录。 */
    @Override
    public List<CmB2bDelivery> listByCollective(String collectiveOrderId) {
        QueryWrapper<CmB2bDelivery> qw = new QueryWrapper<>();
        qw.eq("collective_order_id", collectiveOrderId);
        return list(qw);
    }

    /** 按门店查询全部发货记录。 */
    @Override
    public List<CmB2bDelivery> listByStore(String storeId) {
        QueryWrapper<CmB2bDelivery> qw = new QueryWrapper<>();
        qw.eq("store_id", storeId);
        return list(qw);
    }

    /** 查询发货记录详情，不存在时抛异常。 */
    @Override
    public CmB2bDelivery detail(String id) {
        CmB2bDelivery delivery = getById(id);
        if (delivery == null) {
            throw new JeecgBootException("发货单不存在");
        }
        return delivery;
    }

    /** 标记发货异常（status=3），记录异常原因备查。 */
    @Override
    public void markException(String id, String remark) {
        CmB2bDelivery d = getById(id);
        if (d == null) {
            throw new JeecgBootException("发货单不存在");
        }
        d.setStatus(3);
        d.setReceiveRemark(remark);
        d.setUpdateTime(new Date());
        updateById(d);
    }
}
