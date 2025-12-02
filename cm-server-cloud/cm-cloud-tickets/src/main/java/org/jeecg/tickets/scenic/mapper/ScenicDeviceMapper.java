package org.jeecg.tickets.scenic.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.scenic.entity.ScenicDevice;
import org.jeecg.tickets.scenic.entity.ScenicSpot;

import java.util.List;

public interface ScenicDeviceMapper {
    Integer count(@Param("scenicId") String scenicId, @Param("sn") String sn, @Param("deviceName") String deviceName);

    List<ScenicSpot> page(@Param("scenicId") String scenicId,@Param("sn") String sn, @Param("deviceName") String deviceName, @Param("offset") int offset, @Param("pageSize") Integer pageSize);

    void save(@Param("scenicDevice") ScenicDevice scenicDevice);

    void edit(@Param("scenicDevice") ScenicDevice scenicDevice);
}
