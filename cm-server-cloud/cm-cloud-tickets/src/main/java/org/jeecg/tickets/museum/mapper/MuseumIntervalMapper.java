package org.jeecg.tickets.museum.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.MuseumInterval;

import java.util.Date;
import java.util.List;

public interface MuseumIntervalMapper {
    void clearInterval(@Param("museumId") String museumId);

    void batchSave(@Param("intervals")List<MuseumInterval> intervalList);

    List<MuseumInterval> getIntervals(@Param("museumId") String museumId);
}
