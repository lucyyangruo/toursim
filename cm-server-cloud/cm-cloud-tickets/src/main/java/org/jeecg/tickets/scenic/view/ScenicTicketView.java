package org.jeecg.tickets.scenic.view;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class ScenicTicketView {
    String scenicId;
    String scenicName;
    String ticketCode;
    String ticketName;
    String ticketSummary;
    BigDecimal ticketPrice;
    String ticketCategory;
    String ticketType;
    String ticketStatus;
    String verificationCategory;
    String verificationChannel;
    Integer verificationTimes;
    Integer saleNum;
}
