package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.TicketItem;

import java.util.List;

public interface TicketItemMapper {
    List<TicketItem> page(@Param("ticketName") String ticketName,@Param("userId")  String userId,@Param("offset") int offset, @Param("pageSize") Integer pageSize);

    Integer count(@Param("ticketName") String ticketName,@Param("userId")  String userId);

    TicketItem getTicketById(@Param("ticketItemId")  String ticketItemId);

    TicketItem getTicketByVerificationCode(@Param("verificationCode")  String verificationCode);

    void update(@Param("item") TicketItem ticketItem);

    void save(@Param("item") TicketItem ticketItem);

    List<TicketItem> getTicketByIdentityCode(@Param("identityCode")  String identityCode,@Param("date")  String date);

    List<TicketItem> getTicketByOrderCode(@Param("orderCode") String orderCode);

    List<TicketItem> pushTodayTicketsToGates();

    void updateVerifyCode(@Param("verificationCode")  String verificationCode,@Param("qrCode")  String qrCode);
}
