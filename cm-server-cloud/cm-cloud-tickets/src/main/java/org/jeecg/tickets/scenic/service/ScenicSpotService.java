package org.jeecg.tickets.scenic.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.mapper.ScenicSpotMapper;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;
import java.util.List;

@Service
public class ScenicSpotService {

    @Resource
    private ScenicSpotMapper scenicSpotMapper;

    public Page<ScenicSpot> page(String scenicName, Integer pageNo, Integer pageSize) {
        Page<ScenicSpot> page = new Page<>(pageNo, pageSize);
        Integer count = scenicSpotMapper.count(scenicName);
        List<ScenicSpot> scenicSpotList = scenicSpotMapper.page(scenicName, (pageNo - 1) * pageSize, pageSize);
        page.setRecords(scenicSpotList);
        page.setTotal(count);
        return page;
    }
    public Page<ScenicSpot> apiPage(String scenicName, String currentCoordinate, Integer current, Integer pageSize) {
        Page<ScenicSpot> page = new Page<>(current, pageSize);
        Integer count = scenicSpotMapper.count(scenicName);
        List<ScenicSpot> scenicSpotList = scenicSpotMapper.apiPage(scenicName,currentCoordinate, (current - 1) * pageSize, pageSize);
        page.setRecords(scenicSpotList);
        page.setTotal(count);
        return page;
    }
    public void add(ScenicSpot scenicSpot) {
        String id = IdWorker.getIdStr();
        scenicSpot.setId(id);
        scenicSpotMapper.add(scenicSpot);
    }

    public void edit(ScenicSpot scenicSpot) {
        scenicSpotMapper.edit(scenicSpot);
    }

    public ScenicSpot detail(String id) {
        return scenicSpotMapper.getSpotById(id);
    }


    public void editIntro(ScenicSpot scenicSpot) {
        scenicSpotMapper.editIntro(scenicSpot);
    }

    public String getIntro(String id) {
        return scenicSpotMapper.getIntro(id);
    }

    public List<String> checkUserManager(String userId) {
        return scenicSpotMapper.checkUserManager(userId);
    }
}
