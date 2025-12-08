package org.jeecg.tickets.museum.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.Museum;

public interface MuseumMapper {
    void add(@Param("museum") Museum museum);

    void edit(@Param("museum")Museum museum);
}
