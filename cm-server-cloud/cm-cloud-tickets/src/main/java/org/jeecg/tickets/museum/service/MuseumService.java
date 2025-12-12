package org.jeecg.tickets.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jeecg.tickets.museum.entity.Museum;
import org.jeecg.tickets.museum.entity.MuseumInterval;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.mapper.MuseumIntervalMapper;
import org.jeecg.tickets.museum.mapper.MuseumMapper;
import org.jeecg.tickets.museum.mapper.MuseumReserveMapper;
import org.jeecg.tickets.museum.view.MuseumIntervalView;
import org.jeecg.tickets.museum.view.MuseumReserveView;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

@Service
public class MuseumService {
    @Resource
    MuseumMapper museumMapper;
    @Resource
    MuseumIntervalMapper museumIntervalMapper;
    @Resource
    MuseumReserveMapper museumReserveMapper;

    public Page<Museum> page(Integer pageNo, Integer pageSize) {
        Page<Museum> page = new Page<>(pageNo, pageSize);
        Integer count = museumMapper.count();
        List<Museum> museums = museumMapper.page((pageNo-1)* pageSize,pageSize);
        return page;
    }

    public void save(Museum museum) {
        museumMapper.save(museum);
    }
    public void edit(Museum museum) {
        museumMapper.edit(museum);
    }

    public void setInterval(MuseumIntervalView intervalView) {
        List<MuseumInterval> intervalList = intervalView.getIntervals();
        for (MuseumInterval museumInterval : intervalList) {
            museumInterval.setMuseumId(intervalView.getMuseumId());
        }
        museumIntervalMapper.clearInterval(intervalView.getMuseumId());
        museumIntervalMapper.batchSave(intervalList);
    }

    public List<MuseumInterval> getIntervals(String museumId) {
        return museumIntervalMapper.getIntervals(museumId);
    }

    public List<MuseumReserve> getReserve(String museumId) {
        return museumReserveMapper.getReserve(museumId);
    }

    public void addReserve(MuseumReserveView museumReserveView) {
        List<MuseumReserve> museumReserveList = museumReserveView.getReserves();
        for (MuseumReserve museumReserve : museumReserveList) {
            museumReserve.setMuseumId(museumReserveView.getMuseumId());
        }
        museumReserveMapper.saveBatch(museumReserveList);
    }

    public void importReserve(MultipartFile file, String museumId) {
        List<MuseumReserve> museumReserveList = readFile(file);
        for (MuseumReserve museumReserve : museumReserveList) {
            museumReserve.setMuseumId(museumId);
        }
        museumReserveMapper.saveBatch(museumReserveList);
    }

    private List<MuseumReserve> readFile(MultipartFile file) {
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            //TODO 解析

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return  null;
    }
}
