package org.jeecg.tickets.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.museum.entity.Museum;
import org.jeecg.tickets.museum.entity.MuseumInterval;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.service.MuseumService;
import org.jeecg.tickets.museum.view.MuseumIntervalView;
import org.jeecg.tickets.museum.view.MuseumReserveView;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/tickets/museum")
public class MuseumController {
    private final MuseumService museumService;

    public MuseumController(MuseumService museumService) {
        this.museumService = museumService;
    }

    @RequestMapping("/page")
    public Result page(Integer pageNo, Integer pageSize) {
        Page<Museum> page = museumService.page(pageNo,pageSize);
        return Result.ok(page);
    }

    @RequestMapping("/add")
    public Result add(@RequestBody Museum museum) {
        museumService.save(museum);
        return Result.ok();
    }
    @RequestMapping("/edit")
    public Result edit(@RequestBody Museum museum) {
        museumService.edit(museum);
        return Result.ok();
    }
    @RequestMapping("/set/interval")
    public Result setInterval(@RequestBody MuseumIntervalView intervalView) {
        museumService.setInterval(intervalView);
        return Result.ok();
    }
    @RequestMapping("/get/interval")
    public Result getInterval(String museumId) {
        List<MuseumInterval> intervalList = museumService.getIntervals(museumId);
        return Result.ok(intervalList);
    }
    @RequestMapping("/add/reserve")
    public Result addReserve(@RequestBody MuseumReserveView museumReserveView) {
        museumService.addReserve(museumReserveView);
        return Result.ok();
    }
    @RequestMapping("/import/reserve")
    public Result importReserve(MultipartFile file, String museumId) {
        museumService.importReserve(file,museumId);
        return Result.ok();
    }
    @RequestMapping("/get/reserve")
    public Result getReserve(String museumId) {
        List<MuseumReserve> intervalList = museumService.getReserve(museumId);
        return Result.ok(intervalList);
    }
}
