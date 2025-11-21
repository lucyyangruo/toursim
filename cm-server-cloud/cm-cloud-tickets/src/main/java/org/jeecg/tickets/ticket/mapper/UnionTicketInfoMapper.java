package org.jeecg.tickets.ticket.mapper;

import org.apache.ibatis.annotations.Param;
import org.jeecg.tickets.ticket.entity.UnionTicketInfo;

import java.util.List;

public interface UnionTicketInfoMapper {
    List<UnionTicketInfo> getCombinedInfo(@Param("unionCode") String unionCode);

    void batchSave(@Param("ticketInfos") List<UnionTicketInfo> ticketInfos);

    void clearCombinedInfo(@Param("ticketCode") String ticketCode);
}
