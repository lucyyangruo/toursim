package org.jeecg.tickets.scenic.view;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class ScenicTicketView {
    String scenicId;
    String ticketCode;
    String ticketName;
    String ticketSummary;
    BigDecimal ticketPrice;
    String ticketCategory;
    String ticketType;
    String verificationCategory;
    String verificationChannel;
}
