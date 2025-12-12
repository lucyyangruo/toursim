package org.jeecg.tickets.museum.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.Museum;

import java.util.List;

public interface MuseumMapper {
    void save(@Param("museum") Museum museum);

    void edit(@Param("museum")Museum museum);

    Integer count();

    List<Museum> page(@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);
}
