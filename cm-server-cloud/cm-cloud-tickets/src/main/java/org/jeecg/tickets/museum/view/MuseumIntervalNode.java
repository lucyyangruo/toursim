package org.jeecg.tickets.museum.view;

import lombok.Data;

@Data
public class MuseumIntervalNode {
    String beginTime;
    String endTime;
    String label;
    Integer number;
    public MuseumIntervalNode() {

    }
}
