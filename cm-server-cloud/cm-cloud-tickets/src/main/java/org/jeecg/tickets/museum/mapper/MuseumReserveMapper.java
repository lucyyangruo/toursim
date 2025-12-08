package org.jeecg.tickets.museum.mapper;

import org.jeecg.tickets.museum.entity.MuseumReserve;

import java.util.List;

public interface MuseumReserveMapper {
    List<MuseumReserve> getReserve(String museumId);

    void saveBatch(List<MuseumReserve> museumReserveList);
}
