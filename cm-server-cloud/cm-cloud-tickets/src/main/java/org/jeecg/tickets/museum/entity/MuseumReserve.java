package org.jeecg.tickets.museum.entity;


import lombok.Data;

import java.util.Date;
@Data
public class MuseumReserve {
    String museumId;
    String name;
    String identityCode;
    Date beginTime;
    Date endTime;
    String reserveStatus;
    String verificationCode;
    Date arrivalTime;
}
