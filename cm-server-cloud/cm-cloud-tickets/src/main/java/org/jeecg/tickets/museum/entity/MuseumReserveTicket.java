package org.jeecg.tickets.museum.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class MuseumReserveTicket {
    String museumId;
    String museumName;
    String userId;
    String verificationCode;
    Date beginTime;
    Date endTime;
    Integer number;
    String status;
    List<MuseumReserve> reserveList;

}
