package org.jeecg.tickets.ticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.tickets.ticket.entity.CmDhUserWriteOff;

import java.util.List;

public interface CmDhUserWriteOffMapper extends BaseMapper<CmDhUserWriteOff> {
    List<String> queryTodayWriteOffUserIdList();
}
