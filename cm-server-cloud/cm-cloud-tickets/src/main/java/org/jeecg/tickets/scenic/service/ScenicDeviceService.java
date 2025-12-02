package org.jeecg.tickets.scenic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.tickets.scenic.entity.ScenicDevice;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.mapper.ScenicDeviceMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ScenicDeviceService {
    @Resource
    private ScenicDeviceMapper scenicDeviceMapper;
    public Page<ScenicSpot> page(String scenicId,String sn, String deviceName, Integer pageNo, Integer pageSize) {
        Page<ScenicSpot> page = new Page<>(pageNo, pageSize);
        Integer count = scenicDeviceMapper.count(scenicId,sn,deviceName);
        List<ScenicSpot> scenicSpotList = scenicDeviceMapper.page(scenicId,sn,deviceName, (pageNo - 1) * pageSize, pageSize);
        page.setRecords(scenicSpotList);
        page.setTotal(count);
        return page;
    }

    public void add(ScenicDevice scenicDevice) {
        scenicDeviceMapper.save(scenicDevice);
    }

    public void edit(ScenicDevice scenicDevice) {
        scenicDeviceMapper.edit(scenicDevice);
    }
}
