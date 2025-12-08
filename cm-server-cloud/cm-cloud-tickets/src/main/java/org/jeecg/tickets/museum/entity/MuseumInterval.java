package org.jeecg.tickets.museum.entity;

import lombok.Data;

import java.util.Date;

/**
 * 入馆时段
 */
@Data
public class MuseumInterval {
    String museumId;
    Date beginTime;
    Date endTime;
    Integer limitNumber;

}
