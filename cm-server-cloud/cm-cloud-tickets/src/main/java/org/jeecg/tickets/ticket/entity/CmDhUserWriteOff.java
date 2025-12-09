package org.jeecg.tickets.ticket.entity;

import lombok.Data;

@Data
public class CmDhUserWriteOff {
    private String id;
    private String identityCode;
    private Integer emCardType;
    private Integer ndoor;
    private String szCitizenIdNo;
    private Integer emMethod;
    private String bStatus;
    private String szRole;
    private String stuTime;
}
