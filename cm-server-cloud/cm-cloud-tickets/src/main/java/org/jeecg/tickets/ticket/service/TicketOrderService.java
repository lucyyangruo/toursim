package org.jeecg.tickets.ticket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.enums.OrderStatus;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.TicketItemStatus;
import org.jeecg.tickets.ticket.enums.TicketStatus;
import org.jeecg.tickets.ticket.mapper.TicketItemMapper;
import org.jeecg.tickets.ticket.mapper.TicketOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class TicketOrderService {

    @Resource
    private TicketOrderMapper ticketOrderMapper;
    @Resource
    private TicketItemMapper ticketItemMapper;
    @Resource
    ICmPaymentApi paymentApi;
    @Autowired
    private TicketRefundInfoService ticketRefundInfoService;
    @Autowired
    private TicketVerificationService ticketVerificationService;
    @Autowired
    private ScenicTicketService scenicTicketService;

    public void save(TicketOrder ticketOrder) {

        ticketOrderMapper.saveOrder(ticketOrder);
    }

    public TicketOrder getOrderByCode(String orderCode) {
       return ticketOrderMapper.getOrderByCode(orderCode);
    }

    public void updateStatus(TicketOrder order) {
        ticketOrderMapper.updateStatus(order);
    }

    public Page<TicketOrder> page(String userId, Integer current, Integer pageSize) {
        Page page = new Page(current, pageSize);
        List<TicketOrder> ticketOrders = ticketOrderMapper.page(userId, (current - 1) * pageSize, pageSize);
        Integer count = ticketOrderMapper.count(userId);
        page.setRecords(ticketOrders);
        page.setTotal(count);
        return page;
    }
    @Transactional
    public void refundApply(TicketRefundInfo refundInfo) {
        String orderCode = refundInfo.getOrderCode();
        TicketOrder ticketOrder =  ticketOrderMapper.getOrderByCode(orderCode);
        if (ticketOrder == null) {
            throw new JeecgBootException("未找到订单,请确认订单有效");
        }
        if (!OrderStatus.PAY.code.equals(ticketOrder.getOrderStatus())) {
            throw new JeecgBootException("订单状态不符合退款要求");
        }
        List<TicketItem> items = ticketItemMapper.getTicketByOrderCode(orderCode);
        BigDecimal refundAmount = BigDecimal.ZERO;
        for (TicketItem item : items) {
            if (TicketItemStatus.EFFECTIVE.code.equals(item.getTicketStatus())) {
               Integer times =  ticketVerificationService.getTimes(item.getVerificationCode());
               switch (TicketCategory.getTicketCategory(item.getTicketCategory())) {
                   case SCENIC:
                   case SERVICE:
                   case TRAFFIC:
                     ScenicTicketView view  = scenicTicketService.detail(item.getTicketCode());
                     refundAmount = refundAmount.add(view.getTicketPrice().multiply(new BigDecimal(times)).multiply(new BigDecimal(100)));
               }

            }
            item.setTicketStatus(TicketItemStatus.DEPRECATED.code);
           ticketItemMapper.update(item);
        }
        if (ticketOrder.getPrice().compareTo(refundAmount.intValue()) < 0){
            throw new JeecgBootException("金额异常，请联系管理员处理");
        }
        ticketOrder.setOrderStatus(OrderStatus.APPLY_REFUND.code);
        ticketOrderMapper.updateStatus(ticketOrder);
        refundInfo.setRefundTime(new Date());
        refundInfo.setRefundAmount(refundAmount.intValue());
        ticketRefundInfoService.save(refundInfo);
    }


    public List<Map<String, Object>> countTicketNumber(Date date) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        return this.ticketOrderMapper.countTicketNumber(date,loginUser.getId());
    }

    public List<Map<String, Object>> countSale(Date date) {
        return this.ticketOrderMapper.countSale(date);
    }

    public Page adminPage(Date date, Integer pageNo, Integer pageSize) {
        Page page = new Page(pageNo, pageSize);
        List<TicketOrder> ticketOrders = ticketOrderMapper.adminPage (date, (pageNo - 1) * pageSize, pageSize);
        Integer count = ticketOrderMapper.adminCount(date);
        page.setRecords(ticketOrders);
        page.setTotal(count);
        return page;
    }

    public List<Map<String, Object>> countSaleDays(Date date) {
       return this.ticketOrderMapper.countSaleDays(date);
    }
    public List<Map<String, Object>> countSaleDetails(Date beginDate,Date endDate) {
        return this.ticketOrderMapper.countSaleDetails(beginDate,endDate);
    }

    public Map<String, Object> countSpotSale(String scenicId, Date beginDate,Date endDate) {
        return this.ticketOrderMapper.countSpotSale(scenicId,beginDate,endDate);
    }
}
