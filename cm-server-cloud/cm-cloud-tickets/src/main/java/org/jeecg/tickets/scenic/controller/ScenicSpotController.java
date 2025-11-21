package org.jeecg.tickets.scenic.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets/scenic/spot")
public class ScenicSpotController {
    private final ScenicSpotService scenicSpotService;

    public ScenicSpotController(ScenicSpotService scenicSpotService) {
        this.scenicSpotService = scenicSpotService;
    }

    @RequestMapping("/page")
    public Result page(String scenicName, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicSpotService.page(scenicName, pageNo, pageSize);

        return Result.ok(page);
    }

    @RequestMapping("/add")
    public Result add(@RequestBody ScenicSpot scenicSpot) {
        scenicSpotService.add(scenicSpot);
        return Result.ok();
    }

    @RequestMapping("/edit")
    public Result edit(@RequestBody ScenicSpot scenicSpot) {
        scenicSpotService.edit(scenicSpot);
        return Result.ok();
    }

    @RequestMapping("/detail")
    public Result detail(String id) {
        ScenicSpot scenicSpot = scenicSpotService.detail(id);
        return Result.ok(scenicSpot);
    }
    @RequestMapping("/get/intro")
    public Result getIntro(String id) {
        Result r = Result.ok(scenicSpotService.getIntro(id));
        r.setMessage("");
        return r;
    }
    @RequestMapping("/edit/intro")
    public Result editIntro(@RequestBody ScenicSpot scenicSpot) {
        scenicSpotService.editIntro(scenicSpot);
        return Result.ok();
    }
}
