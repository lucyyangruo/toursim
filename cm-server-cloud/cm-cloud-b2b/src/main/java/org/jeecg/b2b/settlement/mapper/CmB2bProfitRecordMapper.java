package org.jeecg.b2b.settlement.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.settlement.entity.CmB2bProfitRecord;
import org.jeecg.b2b.settlement.vo.ProfitSummaryVO;
import org.jeecg.b2b.settlement.vo.ProfitTrendVO;

import java.util.Date;
import java.util.List;

@Mapper
public interface CmB2bProfitRecordMapper extends BaseMapper<CmB2bProfitRecord> {

    /**
     * 查询指定时间段内的利润汇总
     */
    ProfitSummaryVO selectSummary(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    /**
     * 查询指定时间段内的每日利润趋势
     */
    List<ProfitTrendVO> selectTrend(@Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
