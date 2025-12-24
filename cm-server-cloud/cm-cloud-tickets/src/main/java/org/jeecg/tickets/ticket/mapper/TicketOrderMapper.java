package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.poi.ss.formula.functions.T;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface TicketOrderMapper {
    void saveOrder(@Param("ticketOrder") TicketOrder ticketOrder);

    TicketOrder getOrderByCode(@Param("orderCode") String orderCode);

    void updateStatus(@Param("ticketOrder") TicketOrder order);

    List<TicketOrder> page(@Param("userId")  String userId,@Param("offset") int offset, @Param("pageSize") Integer pageSize);

    Integer count(@Param("userId")  String userId);

    List<TicketOrder> adminPage(@Param("date")Date date,@Param("offset") int offset, @Param("pageSize") Integer pageSize);

    Integer adminCount(@Param("date")Date date);

    List<Map<String, Object>> countTicketNumber(@Param("date")Date date,@Param("userId")String userId);

    List<Map<String, Object>> countSale(@Param("date")Date date);

    List<Map<String, Object>> countSaleDays(@Param("date")Date date);

    List<Map<String, Object>> countSaleDetails(@Param("beginDate") Date beginDate,@Param("endDate") Date endDate);

    Map<String, Object> countSpotSale(String scenicId, Date beginDate, Date endDate);
}
