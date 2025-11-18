package org.jeecg.tickets.scenic.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 *景区
 */
@Data
public class ScenicSpot {
    String id;
    String scenicName;
    String scenicLevel;
    String summary;
    String coverUri;
    String intro;
    String address;
    String coordinate;
    String openingTime;
    String closingTime;
    String status;
    BigDecimal distance;

}
