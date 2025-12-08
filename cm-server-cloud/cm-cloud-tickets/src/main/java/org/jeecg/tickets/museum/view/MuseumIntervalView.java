package org.jeecg.tickets.museum.view;

import lombok.Data;
import org.jeecg.tickets.museum.entity.MuseumInterval;

import java.util.ArrayList;
import java.util.List;

@Data
public class MuseumIntervalView {
    String museumId;
    List<MuseumInterval> intervals = new ArrayList<>();
}
