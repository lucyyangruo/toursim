package org.jeecg.tickets.museum.entity;

import lombok.Data;

@Data
public class TicketCommand {
    Integer commandId;
    String command;
    String snCode;
    String state;
    Integer retryNum;
    String failReason;
    String executeTime;

}
