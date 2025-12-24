package org.jeecg.tickets.museum.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.Museum;
import org.jeecg.tickets.museum.view.MuseumView;

import java.util.List;

public interface MuseumMapper {
    void save(@Param("museum") Museum museum);

    void edit(@Param("museum")Museum museum);

    Integer count(@Param("museumName") String museumName);

    List<Museum> page(@Param("museumName") String museumName,@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);

    MuseumView detail(@Param("museumId") String museumId);
}
