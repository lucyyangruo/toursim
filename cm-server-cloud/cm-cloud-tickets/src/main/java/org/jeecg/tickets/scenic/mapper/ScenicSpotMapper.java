package org.jeecg.tickets.scenic.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.scenic.entity.ScenicSpot;

import java.util.List;

public interface ScenicSpotMapper {
    Integer count(@Param("scenicName") String scenicName);

    List<ScenicSpot> page(@Param("scenicName") String scenicName, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    void add(@Param("scenicSpot") ScenicSpot scenicSpot);

    void edit(@Param("scenicSpot") ScenicSpot scenicSpot);

    ScenicSpot getSpotById(@Param("id") String id);

    List<ScenicSpot> apiPage(@Param("scenicName") String scenicName,@Param("currentCoordinate") String currentCoordinate,  @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    void editIntro(@Param("scenicSpot")  ScenicSpot scenicSpot);

    String getIntro(@Param("id")  String id);

    List<String> checkUserManager(@Param("userId") String userId);
}
