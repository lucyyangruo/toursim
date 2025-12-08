package org.jeecg.tickets.museum.mapper;

import org.jeecg.tickets.museum.entity.MuseumInterval;

import java.util.List;

public interface MuseumIntervalMapper {
    void clearInterval(String museumId);

    void batchSave(List<MuseumInterval> intervalList);

    List<MuseumInterval> getIntervals(String museumId);
}
