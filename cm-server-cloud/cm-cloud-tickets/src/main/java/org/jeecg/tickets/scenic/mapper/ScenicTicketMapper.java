package org.jeecg.tickets.scenic.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.view.ScenicTicketView;

import java.util.List;

public interface ScenicTicketMapper {
    List<ScenicTicketView> page(@Param("scenicId") String scenicId,@Param("ticketName") String ticketName,
                                @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    Integer count(@Param("scenicId") String scenicId,@Param("ticketName") String ticketName);

    void add(@Param("scenicTicket") ScenicTicket scenicTicket);

    void edit(@Param("scenicTicket")  ScenicTicket scenicTicket);

    ScenicTicketView detail(@Param("ticketCode")  String ticketCode);

    List<ScenicTicketView> list(@Param("scenicId")String scenicId);
}
