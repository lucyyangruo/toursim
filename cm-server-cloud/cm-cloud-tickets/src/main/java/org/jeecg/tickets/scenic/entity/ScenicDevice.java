package org.jeecg.tickets.scenic.entity;

import lombok.Data;

/**
 * 景区设备
 */
@Data
public class ScenicDevice {
    String scenicId;
    String sn;
    String deviceName;
    String deviceSummary;
    String deviceBrand;
    String deviceCategory;
    String devicePosition;
    Integer deviceStatus;
}
