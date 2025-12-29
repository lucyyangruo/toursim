package org.jeecg.tickets.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.entity.MuseumReserveTicket;
import org.jeecg.tickets.museum.mapper.MuseumReserveMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class MuseumReserveService {
    @Resource
    MuseumReserveMapper museumReserveMapper;

    public List<MuseumReserve> verifyReserve(String verificationCode, String museumId) {
        List<MuseumReserve> availableReserve = museumReserveMapper.availableReserve(verificationCode,museumId);
        if (availableReserve.size()==0){
            throw new JeecgBootException("无有效入场凭证");
        }
        for (MuseumReserve museumReserve:availableReserve){
            if (LocalDateTime.now().isBefore(LocalDateTime.from(museumReserve.getBeginTime().toInstant().atZone(ZoneId.systemDefault())))){
                throw new JeecgBootException("未到入场时间");
            }
            if (LocalDateTime.now().isAfter(LocalDateTime.from(museumReserve.getEndTime().toInstant().atZone(ZoneId.systemDefault())))){
                throw new JeecgBootException("预约时间已过期，请重新预约");
            }
        }
        return availableReserve;
    }

    public void arrive(String verificationCode, String identityCodeStr) {
        String[] identityCodeArr = identityCodeStr.split(",");
        for (String identityCode : identityCodeArr) {
            museumReserveMapper.arrive(verificationCode,identityCode);
        }
        List<MuseumReserve> availableReserve = museumReserveMapper.availableReserveByCode(verificationCode);
        if (availableReserve.size()==0){
            museumReserveMapper.arriveReserveTicket(verificationCode);
        }
    }

    public Page<MuseumReserveTicket> getMineReserves(Integer pageNo, Integer pageSize) {
        Page page = new Page<>(pageNo, pageSize);
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = loginUser.getId();
        page.setRecords(museumReserveMapper.getMineReserve(userId,(pageNo -1) * pageSize,pageSize));
        page.setTotal(museumReserveMapper.countMineReserve(userId));
        return page;
    }

    public void cancelReserves(String verificationCode) {
        this.museumReserveMapper.cancelReserve(verificationCode);
        this.museumReserveMapper.cancelReserveTicket(verificationCode);

    }

    public Page adminPage(String museumId,  String beginTime, String endTime, String identityCode, Integer pageNo, Integer pageSize) {
        Page page = new Page<>(pageNo, pageSize);
        Integer count = this.museumReserveMapper.adminCount(museumId,beginTime,endTime,identityCode);
        List<MuseumReserveTicket> museumReserveTickets = this.museumReserveMapper.adminPage(museumId,beginTime,endTime,identityCode,(pageNo -1) * pageSize,pageSize);
        for (MuseumReserveTicket museumReserveTicket:museumReserveTickets){
            museumReserveTicket.setReserveList(this.museumReserveMapper.getReserveByCode(museumReserveTicket.getVerificationCode()));
            museumReserveTicket.setNumber(museumReserveTicket.getReserveList().size());
        }
        page.setTotal(count);
        page.setRecords(museumReserveTickets);
        return page;
    }

    public List<MuseumReserve> getReserveByCode(String verificationCode) {
        return museumReserveMapper.getReserveByCode(verificationCode);
    }

    public List<MuseumReserve> queryByCodeAndState(String verificationCode) {
        return museumReserveMapper.queryByCodeAndState(verificationCode);
    }
}
