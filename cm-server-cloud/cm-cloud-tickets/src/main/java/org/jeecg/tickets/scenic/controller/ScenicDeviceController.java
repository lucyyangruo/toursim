package org.jeecg.tickets.scenic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.scenic.entity.ScenicDevice;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicDeviceService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets/scenic/device")
public class ScenicDeviceController {
    private final ScenicDeviceService scenicDeviceService;

    public ScenicDeviceController(ScenicDeviceService scenicDeviceService) {
        this.scenicDeviceService = scenicDeviceService;
    }

    @RequestMapping("/page")
    public Result page(String scenicId,String sn,String deviceName, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicDeviceService.page(scenicId,sn,deviceName, pageNo, pageSize);

        return Result.ok(page);
    }
    @RequestMapping("/add")
    public Result add(@RequestBody ScenicDevice scenicDevice){
        scenicDeviceService.add(scenicDevice);
        return Result.ok();
    }
    @RequestMapping("/edit")
    public Result edit(@RequestBody ScenicDevice scenicDevice){
        scenicDeviceService.edit(scenicDevice);
        return Result.ok();
    }


}
