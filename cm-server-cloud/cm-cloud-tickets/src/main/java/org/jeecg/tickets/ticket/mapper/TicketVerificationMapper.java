package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.TicketVerification;

public interface TicketVerificationMapper {
    TicketVerification getVerificationByCode(@Param("verificationCode") String verificationCode);

    void reduceOnce(@Param("verificationCode")  String verificationCode);

    void save(@Param("verification")  TicketVerification ticketVerification);

    TicketVerification getVerificationByCodeAndDate(@Param("verificationCode") String verificationCode, @Param("date") String date);

    void updateVerifyCode(String verificationCode, String qrCode);

    Integer getTimes(@Param("verificationCode")  String verificationCode);
}
