package org.jeecg.tickets.museum.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.entity.MuseumReserveGroup;
import org.jeecg.tickets.museum.entity.MuseumReserveTicket;

import java.util.Date;
import java.util.List;

public interface MuseumReserveMapper {
    List<MuseumReserve> getReserve(@Param("museumId") String museumId);

    void saveBatch(@Param("museumReserveList")List<MuseumReserve> museumReserveList);

    List<MuseumReserve> availableReserve(@Param("verificationCode") String verificationCode,@Param("museumId") String museumId);

    void arrive(@Param("verificationCode") String verificationCode,@Param("identityCode") String identityCode);
    void arriveReserveTicket(@Param("verificationCode") String verificationCode);

    void saveTicket(@Param("ticket") MuseumReserveTicket ticket);

    List<MuseumReserveTicket> getMineReserve(@Param("userId") String userId,@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);

    Integer countMineReserve(@Param("userId") String userId);
    Integer getReserveNumber(@Param("museumId") String museumId,@Param("beginTime")  String beginTime,@Param("endTime")  String endTime);

    void saveGroup(@Param("group") MuseumReserveGroup group);
    MuseumReserveGroup getGroup(@Param("verificationCode") String verificationCode);

    void cancelReserve(@Param("verificationCode")String verificationCode);

    void cancelReserveTicket(@Param("verificationCode") String verificationCode);


    Integer checkReserve(@Param("museumId") String museumId,@Param("beginTime") Date beginTime,@Param("endTime") Date endTime,@Param("identityCode") String identityCode);

    List<MuseumReserve> availableReserveByCode(@Param("verificationCode") String verificationCode);

    Integer adminCount(@Param("museumId") String museumId,@Param("beginTime")  String beginTime,@Param("endTime")  String endTime,@Param("identityCode")  String identityCode);

    List<MuseumReserveTicket> adminPage(@Param("museumId") String museumId,@Param("beginTime")  String beginTime,@Param("endTime")  String endTime,@Param("identityCode")  String identityCode,@Param("offset") Integer offset,@Param("pageSize") Integer pageSize);

    List<MuseumReserve> getReserveByCode(@Param("verificationCode") String verificationCode);

    List<MuseumReserve> queryByCodeAndState(@Param("verificationCode") String verificationCode);
}
